package swyp.scholardot.document.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import swyp.scholardot.document.domain.Document;
import swyp.scholardot.document.domain.DocumentFile;
import swyp.scholardot.document.dto.DocumentRenameResponse;
import swyp.scholardot.document.enums.DocumentFileType;
import swyp.scholardot.document.enums.StorageProvider;
import swyp.scholardot.document.exception.DocumentAccessDeniedException;
import swyp.scholardot.document.exception.DocumentNotFoundException;
import swyp.scholardot.document.repository.DocumentRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DocumentServiceRenameTest {

    private static final long OWNER = 7L;
    private static final long DOC_ID = 1L;

    private DocumentRepository documentRepository;
    private DocumentService service;
    private Document document;

    @BeforeEach
    void setUp() {
        documentRepository = mock(DocumentRepository.class);
        service = new DocumentService(documentRepository, null, null, null, null, null, null, null, null);

        document = new Document(OWNER, "2405.12345v1.pdf", "en", "ko", null);
        document.addFile(DocumentFile.create(
                DocumentFileType.ORIGINAL_PDF, StorageProvider.LOCAL,
                "2405.12345v1.pdf", "stored.pdf", "/tmp/stored.pdf", "application/pdf", 10L, null));
        when(documentRepository.findById(DOC_ID)).thenReturn(Optional.of(document));
    }

    @Test
    void renamesAndTrimsTitle() {
        DocumentRenameResponse res = service.rename(DOC_ID, OWNER, "  변분 추론 서베이  ");
        assertEquals("변분 추론 서베이", res.getTitle());
        assertEquals("변분 추론 서베이", document.getTitle());
        assertEquals("2405.12345v1.pdf", res.getOriginalFilename());
    }

    @Test
    void collapsesLineBreaksAndTabs() {
        assertEquals("a b c", service.rename(DOC_ID, OWNER, "a\n\tb   c").getTitle());
    }

    @Test
    void blankTitleRestoresOriginalFilename() {
        service.rename(DOC_ID, OWNER, "임시 이름");
        assertEquals("2405.12345v1.pdf", service.rename(DOC_ID, OWNER, "   ").getTitle());
        assertEquals("2405.12345v1.pdf", service.rename(DOC_ID, OWNER, null).getTitle());
    }

    @Test
    void rejectsTooLongTitle() {
        String tooLong = "가".repeat(DocumentService.MAX_TITLE_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () -> service.rename(DOC_ID, OWNER, tooLong));
        assertEquals("2405.12345v1.pdf", document.getTitle());
    }

    @Test
    void rejectsNonOwner() {
        assertThrows(DocumentAccessDeniedException.class, () -> service.rename(DOC_ID, 99L, "남의 문서"));
        assertEquals("2405.12345v1.pdf", document.getTitle());
    }

    @Test
    void missingDocumentIsNotFound() {
        when(documentRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(DocumentNotFoundException.class, () -> service.rename(2L, OWNER, "x"));
    }

    @Test
    void recordTotalPagesFillsOnlyPositiveValues() {
        service.recordTotalPages(DOC_ID, 0);
        assertEquals(null, document.getTotalPages());
        service.recordTotalPages(DOC_ID, 12);
        assertEquals(12, document.getTotalPages());
    }
}
