package cardy.common.swagger;

import cardy.common.code.BaseCode;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 응답 코드 enum에서 상수를 고르고 문서의 응답에 예시를 붙이는 공통 동작.
 */
final class CodeExamples {

    private static final String JSON_MEDIA_TYPE = "application/json";

    private CodeExamples() {
    }

    /**
     * enum에서 이름이 일치하는 상수를 고른다. 이름을 주지 않으면 모든 상수를 돌려준다.
     * 없는 이름이 있으면 문서 생성 시점에 실패시켜 오타를 드러낸다.
     */
    static <T extends BaseCode> List<T> select(Class<? extends T> type, String[] names) {
        T[] constants = type.getEnumConstants();
        if (constants == null) {
            throw new IllegalArgumentException("enum이 아닌 응답 코드는 문서화할 수 없습니다: " + type.getName());
        }
        Set<String> wanted = Set.of(names);
        Set<String> available = Arrays.stream(constants).map(CodeExamples::nameOf).collect(Collectors.toSet());
        for (String name : wanted) {
            if (!available.contains(name)) {
                throw new IllegalArgumentException("존재하지 않는 응답 코드입니다: " + type.getSimpleName() + "." + name);
            }
        }
        return Arrays.stream(constants)
                .filter(code -> wanted.isEmpty() || wanted.contains(nameOf(code)))
                .toList();
    }

    /**
     * 해당 상태의 JSON 응답에 예시를 추가한다. 응답이 없으면 만든다.
     */
    static ApiResponse addExample(ApiResponses responses, int status, BaseCode code, Object value) {
        String statusCode = String.valueOf(status);
        ApiResponse response = responses.get(statusCode);
        if (response == null) {
            response = new ApiResponse();
            responses.addApiResponse(statusCode, response);
        }
        Content content = response.getContent();
        if (content == null) {
            content = new Content();
            response.setContent(content);
        }
        MediaType mediaType = content.computeIfAbsent(JSON_MEDIA_TYPE, key -> new MediaType());
        mediaType.addExamples(code.getCode(), new Example().description(code.getMessage()).value(value));
        return response;
    }

    private static String nameOf(BaseCode code) {
        return ((Enum<?>) code).name();
    }
}
