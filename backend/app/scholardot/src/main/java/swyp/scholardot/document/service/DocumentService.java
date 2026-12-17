package swyp.scholardot.document.service;

import java.io.IOException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import swyp.scholardot.doc_units.docUnits.docUnitsRepository;
import swyp.scholardot.doc_units.translation.DocUnitTranslationRepository;
import swyp.scholardot.document.domain.Document;
import swyp.scholardot.document.domain.DocumentFile;
import swyp.scholardot.document.dto.DocumentRenameResponse;
import swyp.scholardot.document.dto.DocumentResponse;
import swyp.scholardot.document.exception.DocumentAccessDeniedException;
import swyp.scholardot.document.dto.DocumentUploadRequest;
import swyp.scholardot.document.exception.DocumentNotFoundException;
import swyp.scholardot.document.note.UserDocNoteRepository;
import swyp.scholardot.document.repository.DocumentAssetRepository;
import swyp.scholardot.document.repository.DocumentContentSummaryRepository;
import swyp.scholardot.document.repository.DocumentRepository;
import swyp.scholardot.document.storage.ObjectStorageClient;
import swyp.scholardot.document.storage.StoragePathParser;

@Slf4j
@Service
public class DocumentService {

    /** 표시 이름 최대 길이 (documents.title 컬럼 기본 255보다 여유 있게 제한) */
    static final int MAX_TITLE_LENGTH = 100;

    private final DocumentRepository documentRepository;
    private final DocumentFileService documentFileService;
    private final docUnitsRepository docUnitsRepository;
    private final DocUnitTranslationRepository docUnitTranslationRepository;
    private final UserDocNoteRepository userDocNoteRepository;
    private final DocumentContentSummaryRepository documentContentSummaryRepository;
    private final DocumentAssetRepository documentAssetRepository;
    private final ObjectStorageClient objectStorageClient;
    private final StoragePathParser storagePathParser;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentFileService documentFileService,
            docUnitsRepository docUnitsRepository,
            DocUnitTranslationRepository docUnitTranslationRepository,
            UserDocNoteRepository userDocNoteRepository,
            DocumentContentSummaryRepository documentContentSummaryRepository,
            DocumentAssetRepository documentAssetRepository,
            ObjectStorageClient objectStorageClient,
            StoragePathParser storagePathParser
    ) {
        this.documentRepository = documentRepository;
        this.documentFileService = documentFileService;
        this.docUnitsRepository = docUnitsRepository;
        this.docUnitTranslationRepository = docUnitTranslationRepository;
        this.userDocNoteRepository = userDocNoteRepository;
        this.documentContentSummaryRepository = documentContentSummaryRepository;
        this.documentAssetRepository = documentAssetRepository;
        this.objectStorageClient = objectStorageClient;
        this.storagePathParser = storagePathParser;
    }

    @Transactional
    public DocumentResponse upload(DocumentUploadRequest request) {
        validateUploadRequest(request);

        // 업로드 시점에 PDF 페이지 수를 기록한다. 실패해도 업로드는 진행하고, 파이프라인 Step 1에서 다시 채운다.
        Integer totalPages = null;
        try {
            int pages = PdfTextExtractService.countPagesInBytes(request.getFile().getBytes());
            totalPages = pages > 0 ? pages : null;
        } catch (IOException e) {
            log.warn("업로드 PDF 페이지 수 계산 실패: {}", e.getMessage());
        }

        Document document = new Document(
                request.getOwnerId(),
                request.getTitle().trim(),
                request.getLanguageSrc(),
                request.getLanguageTgt(),
                totalPages
        );

        Document savedDocument = documentRepository.save(document);

        DocumentFile documentFile = documentFileService.uploadOriginalFile(
                request.getOwnerId(),
                savedDocument.getId(),
                request.getFile()
        );

        savedDocument.addFile(documentFile);
        Document updatedDocument = documentRepository.save(savedDocument);

        return new DocumentResponse(
                updatedDocument.getId(),
                documentFile.getId(),
                documentFile.getStoragePath(),
                documentFile.getFileType(),
                updatedDocument.getStatus(),
                documentFile.getOriginalFilename(),
                documentFile.getMimeType(),
                documentFile.getFileSizeBytes()
        );
    }

    /**
     * 문서 표시 이름을 바꾼다. 소유자만 가능하며, 빈 값이면 원본 PDF 파일명으로 되돌린다.
     */
    @Transactional
    public DocumentRenameResponse rename(Long documentId, Long requesterId, String requestedTitle) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        if (!document.getOwnerId().equals(requesterId)) {
            throw new DocumentAccessDeniedException("문서 이름은 문서 소유자만 바꿀 수 있습니다.");
        }

        String originalFilename = document.getOriginalFilename();
        String normalized = normalizeTitle(requestedTitle);
        if (normalized.isEmpty()) {
            if (originalFilename == null || originalFilename.isBlank()) {
                throw new IllegalArgumentException("이름을 입력해 주세요.");
            }
            normalized = originalFilename.trim();
        }
        if (normalized.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("이름은 " + MAX_TITLE_LENGTH + "자 이하로 입력해 주세요.");
        }

        document.rename(normalized);
        return new DocumentRenameResponse(document.getId(), document.getTitle(), originalFilename);
    }

    /** 앞뒤 공백 제거 + 줄바꿈·탭 등 제어문자를 공백 하나로 정리 */
    static String normalizeTitle(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replaceAll("[\\p{Cntrl}\\s]+", " ").trim();
    }

    /** PDF 페이지 수를 문서에 기록한다. 이미 같은 값이면 변경하지 않는다. */
    @Transactional
    public void recordTotalPages(Long documentId, int pages) {
        if (pages <= 0) {
            return;
        }
        documentRepository.findById(documentId).ifPresent(doc -> {
            if (doc.getTotalPages() == null || doc.getTotalPages() != pages) {
                doc.updateTotalPages(pages);
            }
        });
    }

    @Transactional
    public void delete(Long documentId, Long requesterId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        if (!document.getOwnerId().equals(requesterId)) {
            throw new DocumentAccessDeniedException("문서는 소유자만 삭제할 수 있습니다.");
        }

        docUnitTranslationRepository.deleteByDocUnitDocumentId(documentId);
        docUnitsRepository.deleteByDocumentId(documentId);
        userDocNoteRepository.deleteByDocumentId(documentId);
        documentContentSummaryRepository.deleteByDocumentId(documentId);
        documentAssetRepository.deleteByDocumentId(documentId);

        for (DocumentFile file : document.getFiles()) {
            try {
                String key = storagePathParser.getObjectKey(file.getStoragePath());
                objectStorageClient.delete(key);
            } catch (Exception ignored) {
            }
        }

        documentRepository.deleteById(documentId);
    }

    private void validateUploadRequest(DocumentUploadRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException("ownerId is required");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (request.getLanguageSrc() == null || request.getLanguageSrc().isBlank()) {
            throw new IllegalArgumentException("languageSrc is required");
        }
        if (request.getLanguageTgt() == null || request.getLanguageTgt().isBlank()) {
            throw new IllegalArgumentException("languageTgt is required");
        }
        if (request.getFile() == null || request.getFile().isEmpty()) {
            throw new IllegalArgumentException("file is required");
        }
    }
}
