package swyp.scholardot.document.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import swyp.scholardot.document.dto.DocumentTranslationHistoryItemResponse;
import swyp.scholardot.document.repository.DocumentRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentHistoryService {

    private final DocumentRepository documentRepository;
    private final PdfTextExtractService pdfTextExtractService;
    private final DocumentService documentService;

    /**
     * 번역 기록 목록을 조회합니다.
     * <p>
     * 2026-12 이전에 업로드된 문서는 {@code totalPages}가 비어 있으므로, 조회 시점에 원본 PDF에서 한 번 계산해
     * DB에 채웁니다(이후 조회부터는 PDF를 다시 읽지 않음). 계산에 실패한 문서는 null로 두고 목록 조회는 계속합니다.
     * <p>
     * PDF 다운로드가 DB 커넥션을 오래 잡지 않도록 이 메서드는 트랜잭션 밖에서 실행하고,
     * 저장은 {@link DocumentService#recordTotalPages}의 개별 트랜잭션으로 처리합니다.
     */
    public List<DocumentTranslationHistoryItemResponse> getTranslationHistory(Long ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId is required");
        }
        List<DocumentTranslationHistoryItemResponse> items = documentRepository.findTranslationHistoryByOwnerId(ownerId);
        for (DocumentTranslationHistoryItemResponse item : items) {
            if (item.getTotalPages() != null && item.getTotalPages() > 0) {
                continue;
            }
            try {
                int pages = pdfTextExtractService.countPages(item.getDocumentId());
                if (pages > 0) {
                    documentService.recordTotalPages(item.getDocumentId(), pages);
                    item.setTotalPages(pages);
                }
            } catch (Exception e) {
                log.warn("documentId {} - totalPages 백필 실패: {}", item.getDocumentId(), e.getMessage());
            }
        }
        return items;
    }
}
