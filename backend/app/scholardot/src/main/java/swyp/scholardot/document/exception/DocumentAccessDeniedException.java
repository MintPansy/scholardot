package swyp.scholardot.document.exception;

/**
 * 문서 소유자가 아닌 사용자가 문서를 변경하려 할 때 발생합니다. HTTP 403에 매핑됩니다.
 */
public class DocumentAccessDeniedException extends RuntimeException {
    public DocumentAccessDeniedException(String message) {
        super(message);
    }
}
