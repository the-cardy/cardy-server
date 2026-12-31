package cardy.common.swagger;

import cardy.common.code.HttpStatusCode;
import cardy.common.code.SuccessCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.HandlerMethod;

/**
 * {@link ApiSuccess}를 읽어 성공 응답 예시를 문서에 붙인다.
 */
public class ApiSuccessOperationCustomizer implements GlobalOperationCustomizer {

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        // 인터페이스 메서드에 선언한 어노테이션까지 찾는다
        ApiSuccess apiSuccess = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), ApiSuccess.class);
        if (apiSuccess == null) {
            return operation;
        }
        List<SuccessCode> codes = CodeExamples.select(apiSuccess.value(), apiSuccess.codes());
        // 성공 코드의 상태는 응답에 자동 적용되지 않으므로 실제 응답 상태인 @ResponseStatus를 따른다
        int status = successStatus(handlerMethod);
        ApiResponse response = null;
        for (SuccessCode code : codes) {
            response = CodeExamples.addExample(operation.getResponses(), status, code, SuccessExample.of(code));
        }
        if (response != null) {
            response.setDescription(codes.stream().map(SuccessCode::getMessage).collect(Collectors.joining(" / ")));
        }
        return operation;
    }

    private int successStatus(HandlerMethod handlerMethod) {
        ResponseStatus responseStatus = handlerMethod.getMethodAnnotation(ResponseStatus.class);
        return responseStatus == null ? HttpStatusCode.OK : responseStatus.code().value();
    }

    /**
     * 문서 예시용 성공 응답. data의 실제 구조는 응답 스키마에 나오므로 예시에서는 null로 둔다.
     * 문서 생성기는 null 필드를 생략하므로 data를 항상 포함하도록 지정한다.
     */
    private record SuccessExample(
            boolean success,
            String code,
            String message,
            @JsonInclude(JsonInclude.Include.ALWAYS) Object data
    ) {

        static SuccessExample of(SuccessCode code) {
            return new SuccessExample(true, code.getCode(), code.getMessage(), null);
        }
    }
}
