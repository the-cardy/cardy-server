package cardy.common.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 특정 도메인의 의미가 없는 공통 성공 코드.
 */
@Getter
@RequiredArgsConstructor
public enum CommonSuccessCode implements SuccessCode {

    OK(HttpStatusCode.OK, "COMMON-200", "요청에 성공했습니다"),
    CREATED(HttpStatusCode.CREATED, "COMMON-201", "생성에 성공했습니다");

    private final int status;
    private final String code;
    private final String message;
}
