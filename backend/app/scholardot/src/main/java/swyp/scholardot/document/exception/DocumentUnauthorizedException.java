package swyp.scholardot.document.exception;

/**
 * 로그인(JWT)이 필요한 문서 API를 인증 없이 호출했을 때 발생합니다. HTTP 401에 매핑됩니다.
 */
public class DocumentUnauthorizedException extends RuntimeException {
    public DocumentUnauthorizedException(String message) {
        super(message);
    }
}
