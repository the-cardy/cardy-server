package cardy.common.swagger;

import cardy.common.code.SuccessCode;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API 문서에 성공 응답 예시를 붙인다. 문서화 인터페이스의 메서드에 선언한다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiSuccess {

    /**
     * 성공 코드 enum.
     */
    Class<? extends SuccessCode> value();

    /**
     * 문서에 표시할 상수 이름. 비우면 enum의 모든 상수를 표시한다.
     */
    String[] codes() default {};
}
