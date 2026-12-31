package cardy.common.exception;

import cardy.common.code.ErrorCode;
import lombok.Getter;

/**
 * 비즈니스 규칙 위반 예외. {@link ErrorCode}를 담아 던지면 전역 핸들러가 응답으로 바꾼다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    /**
     * 요청마다 달라지는 값. 응답의 {@code data}에 실린다. 없으면 {@code null}.
     */
    private final transient Object data;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, null, null);
    }

    public BusinessException(ErrorCode errorCode, Object data) {
        this(errorCode, data, null);
    }

    /**
     * 원인 예외를 보존한다. 다른 예외를 감싸서 던질 때 사용한다.
     */
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        this(errorCode, null, cause);
    }

    public BusinessException(ErrorCode errorCode, Object data, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.data = data;
    }
}
