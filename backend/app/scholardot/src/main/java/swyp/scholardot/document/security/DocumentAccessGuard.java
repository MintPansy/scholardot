package swyp.scholardot.document.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import swyp.scholardot.common.JwtAuthFilter;
import swyp.scholardot.document.domain.Document;
import swyp.scholardot.document.domain.DocumentFile;
import swyp.scholardot.document.exception.DocumentAccessDeniedException;
import swyp.scholardot.document.exception.DocumentNotFoundException;
import swyp.scholardot.document.exception.DocumentUnauthorizedException;
import swyp.scholardot.document.repository.DocumentFileRepository;
import swyp.scholardot.document.repository.DocumentRepository;

/**
 * 문서 API 접근 제어.
 * <p>
 * SecurityConfig는 {@code /api/**}, {@code /documents/**}를 permitAll로 열어 두고(OAuth·CORS 흐름 때문),
 * 인증·인가는 각 컨트롤러에서 확인한다. 이 가드는 그 확인을 한 곳으로 모은다.
 * <ul>
 *     <li>{@link #requireUserId()} — JWT 로그인 사용자 ID. 없으면 401</li>
 *     <li>{@link #requireOwner(Long)} — 문서가 없으면 404, 소유자가 아니면 403</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class DocumentAccessGuard {

    private final DocumentRepository documentRepository;
    private final DocumentFileRepository documentFileRepository;

    /** 현재 요청의 로그인 사용자 ID를 반환한다. 로그인하지 않았으면 401. */
    public Long requireUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtAuthFilter.ScholardotPrincipal principal
                && principal.userId() != null) {
            return principal.userId();
        }
        throw new DocumentUnauthorizedException("로그인이 필요합니다.");
    }

    /** 로그인 사용자가 문서 소유자인지 확인하고 사용자 ID를 반환한다. */
    @Transactional(readOnly = true)
    public Long requireOwner(Long documentId) {
        Long userId = requireUserId();
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));
        if (!document.getOwnerId().equals(userId)) {
            throw new DocumentAccessDeniedException("이 문서에 접근할 권한이 없습니다.");
        }
        return userId;
    }

    /** 파일 ID 기준으로, 그 파일이 속한 문서의 소유자인지 확인한다. */
    @Transactional(readOnly = true)
    public Long requireFileOwner(Long fileId) {
        Long userId = requireUserId();
        DocumentFile file = documentFileRepository.findById(fileId)
                .orElseThrow(() -> new DocumentNotFoundException("File not found. fileId: " + fileId));
        Document document = file.getDocument();
        if (document == null || !document.getOwnerId().equals(userId)) {
            throw new DocumentAccessDeniedException("이 파일에 접근할 권한이 없습니다.");
        }
        return userId;
    }
}
