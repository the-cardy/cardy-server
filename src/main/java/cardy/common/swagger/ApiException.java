package cardy.common.swagger;

import cardy.common.code.ErrorCode;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API 문서에 에러 코드별 실패 응답 예시를 붙인다. 문서화 인터페이스의 메서드에 선언하며 여러 번 쓸 수 있다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(ApiExceptions.class)
public @interface ApiException {

    /**
     * 에러 코드 enum.
     */
    Class<? extends ErrorCode> value();

    /**
     * 문서에 표시할 상수 이름. 비우면 enum의 모든 상수를 표시한다.
     */
    String[] codes() default {};
}
