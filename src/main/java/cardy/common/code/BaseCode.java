package cardy.common.code;

/**
 * 모든 응답 코드의 공통 계약. {@link ErrorCode}와 {@link SuccessCode}가 확장한다.
 */
public interface BaseCode {

    /**
     * HTTP 상태. 도메인이 Spring 웹 타입을 참조하지 않도록 숫자로 보유한다.
     * 값은 {@link HttpStatusCode}의 상수를 사용한다.
     */
    int getStatus();

    String getCode();

    String getMessage();
}
