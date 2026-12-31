package cardy.common.response;

import cardy.common.code.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 실패 응답 형식. {@code data}는 값이 없어도 항상 응답에 포함하고, 그 밖의 필드는 값이 없으면 제외한다.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        boolean success,
        String code,
        String message,
        @JsonInclude(JsonInclude.Include.ALWAYS)
        Object data,
        LocalDateTime timestamp,
        String path,
        List<FieldError> errors
) implements BaseResponse {

    /**
     * 필드 단위 검증 오류.
     */
    public record FieldError(String field, Object rejectedValue, String reason) {
    }

    public static ErrorResponse of(ErrorCode code, String path) {
        return new ErrorResponse(false, code.getCode(), code.getMessage(), null, LocalDateTime.now(), path, null);
    }

    /**
     * 요청마다 달라지는 값을 {@code data}에 담는다.
     */
    public static ErrorResponse of(ErrorCode code, String path, Object data) {
        return new ErrorResponse(false, code.getCode(), code.getMessage(), data, LocalDateTime.now(), path, null);
    }

    public static ErrorResponse ofFieldErrors(ErrorCode code, String path, List<FieldError> errors) {
        return new ErrorResponse(false, code.getCode(), code.getMessage(), null, LocalDateTime.now(), path, errors);
    }
}
