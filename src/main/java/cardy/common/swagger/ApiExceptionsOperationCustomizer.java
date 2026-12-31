package cardy.common.swagger;

import cardy.common.code.ErrorCode;
import cardy.common.response.ErrorResponse;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.Set;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;

/**
 * {@link ApiException}을 읽어 에러 코드별 실패 응답 예시를 문서에 붙인다. 같은 HTTP 상태의 코드는 한 응답 아래에 모인다.
 */
public class ApiExceptionsOperationCustomizer implements GlobalOperationCustomizer {

    private static final String EXAMPLE_PATH = "";
    private static final String DESCRIPTION = "에러 응답";

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        // 인터페이스 메서드에 선언한 어노테이션까지 찾는다
        Set<ApiException> apiExceptions = AnnotatedElementUtils.findMergedRepeatableAnnotations(
                handlerMethod.getMethod(), ApiException.class, ApiExceptions.class);
        for (ApiException apiException : apiExceptions) {
            for (ErrorCode code : CodeExamples.<ErrorCode>select(apiException.value(), apiException.codes())) {
                ApiResponse response = CodeExamples.addExample(
                        operation.getResponses(), code.getStatus(), code, ErrorResponse.of(code, EXAMPLE_PATH));
                if (response.getDescription() == null) {
                    response.setDescription(DESCRIPTION);
                }
            }
        }
        return operation;
    }
}
