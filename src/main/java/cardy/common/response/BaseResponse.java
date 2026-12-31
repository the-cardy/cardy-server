package cardy.common.response;

/**
 * 모든 API 응답의 최상위 계약. {@link SuccessResponse}와 {@link ErrorResponse}만 구현한다.
 * HTTP 상태는 응답 본문에 넣지 않는다.
 */
public sealed interface BaseResponse permits SuccessResponse, ErrorResponse {

    boolean success();

    String code();

    String message();
}
