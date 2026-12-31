package cardy.common.response;

import cardy.common.code.SuccessCode;

/**
 * 성공 응답 형식. {@code data}는 값이 없어도 항상 응답에 포함한다.
 */
public record SuccessResponse<T>(boolean success, String code, String message, T data)
        implements BaseResponse {

    public static <T> SuccessResponse<T> of(SuccessCode code, T data) {
        return new SuccessResponse<>(true, code.getCode(), code.getMessage(), data);
    }

    public static SuccessResponse<Void> of(SuccessCode code) {
        return new SuccessResponse<>(true, code.getCode(), code.getMessage(), null);
    }
}
