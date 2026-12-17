package swyp.scholardot.document.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import swyp.scholardot.common.JwtAuthFilter;
import swyp.scholardot.document.domain.Document;
import swyp.scholardot.document.domain.DocumentFile;
import swyp.scholardot.document.enums.DocumentFileType;
import swyp.scholardot.document.enums.StorageProvider;
import swyp.scholardot.document.exception.DocumentAccessDeniedException;
import swyp.scholardot.document.exception.DocumentNotFoundException;
import swyp.scholardot.document.exception.DocumentUnauthorizedException;
import swyp.scholardot.document.repository.DocumentFileRepository;
import swyp.scholardot.document.repository.DocumentRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DocumentAccessGuardTest {

    private static final long OWNER = 7L;

    private DocumentRepository documentRepository;
    private DocumentFileRepository documentFileRepository;
    private DocumentAccessGuard guard;

    @BeforeEach
    void setUp() {
        documentRepository = mock(DocumentRepository.class);
        documentFileRepository = mock(DocumentFileRepository.class);
        guard = new DocumentAccessGuard(documentRepository, documentFileRepository);

        Document document = new Document(OWNER, "paper.pdf", "en", "ko", 3);
        DocumentFile file = DocumentFile.create(
                DocumentFileType.ORIGINAL_PDF, StorageProvider.LOCAL,
                "paper.pdf", "stored.pdf", "/tmp/stored.pdf", "application/pdf", 10L, null);
        document.addFile(file);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));
        when(documentRepository.findById(2L)).thenReturn(Optional.empty());
        when(documentFileRepository.findById(10L)).thenReturn(Optional.of(file));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private static void loginAs(long userId) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new JwtAuthFilter.ScholardotPrincipal(userId), null, List.of()));
    }

    @Test
    void anonymousIsUnauthorized() {
        assertThrows(DocumentUnauthorizedException.class, guard::requireUserId);
        assertThrows(DocumentUnauthorizedException.class, () -> guard.requireOwner(1L));
        assertThrows(DocumentUnauthorizedException.class, () -> guard.requireFileOwner(10L));
    }

    @Test
    void ownerIsAllowed() {
        loginAs(OWNER);
        assertEquals(OWNER, guard.requireOwner(1L));
        assertEquals(OWNER, guard.requireFileOwner(10L));
    }

    @Test
    void otherUserIsForbidden() {
        loginAs(99L);
        assertThrows(DocumentAccessDeniedException.class, () -> guard.requireOwner(1L));
        assertThrows(DocumentAccessDeniedException.class, () -> guard.requireFileOwner(10L));
    }

    @Test
    void missingDocumentIsNotFound() {
        loginAs(OWNER);
        assertThrows(DocumentNotFoundException.class, () -> guard.requireOwner(2L));
    }
}
