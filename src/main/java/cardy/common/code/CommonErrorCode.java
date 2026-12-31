package cardy.common.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.event.Level;

/**
 * 특정 도메인에 속하지 않는 공통 에러 코드.
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT(HttpStatusCode.BAD_REQUEST, "COMMON-400", "잘못된 요청입니다", Level.INFO),
    UNAUTHORIZED(HttpStatusCode.UNAUTHORIZED, "COMMON-401", "인증이 필요합니다", Level.INFO),
    FORBIDDEN(HttpStatusCode.FORBIDDEN, "COMMON-403", "권한이 없습니다", Level.INFO),
    NOT_FOUND(HttpStatusCode.NOT_FOUND, "COMMON-404", "리소스를 찾을 수 없습니다", Level.INFO),
    METHOD_NOT_ALLOWED(HttpStatusCode.METHOD_NOT_ALLOWED, "COMMON-405", "허용되지 않은 요청 메서드입니다", Level.INFO),
    CONFLICT(HttpStatusCode.CONFLICT, "COMMON-409", "요청이 겹쳤습니다. 잠시 후 다시 시도해주세요", Level.INFO),
    UNSUPPORTED_MEDIA_TYPE(HttpStatusCode.UNSUPPORTED_MEDIA_TYPE, "COMMON-415", "지원하지 않는 요청 형식입니다", Level.INFO),
    INTERNAL(HttpStatusCode.INTERNAL_SERVER_ERROR, "COMMON-500", "서버 오류입니다", Level.ERROR);

    private final int status;
    private final String code;
    private final String message;
    private final Level logLevel;
}
