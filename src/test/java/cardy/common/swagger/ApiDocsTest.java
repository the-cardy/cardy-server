package cardy.common.swagger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cardy.common.code.CommonErrorCode;
import cardy.common.code.CommonSuccessCode;
import cardy.common.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ApiDocsTest.SampleDocsController.class)
class ApiDocsTest {

    private static final String OPERATION = "$.paths['/docs-samples/{id}'].post";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("문서화 인터페이스에 선언한 설명과 성공·에러 응답 예시가 API 문서에 나온다")
    void apiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(OPERATION + ".summary").value("샘플 생성"))
                .andExpect(jsonPath(OPERATION + ".tags[0]").value("샘플"))
                .andExpect(jsonPath(OPERATION + ".responses['201'].content['application/json']"
                        + ".examples['COMMON-201'].value.code").value("COMMON-201"))
                .andExpect(jsonPath(OPERATION + ".responses['201'].content['application/json']"
                        + ".examples['COMMON-201'].value.data").hasJsonPath())
                .andExpect(jsonPath(OPERATION + ".responses['201'].content['application/json'].schema").exists())
                .andExpect(jsonPath(OPERATION + ".responses['400'].content['application/json']"
                        + ".examples['COMMON-400'].value.success").value(false))
                .andExpect(jsonPath(OPERATION + ".responses['409'].content['application/json']"
                        + ".examples['COMMON-409'].value.message").value(CommonErrorCode.CONFLICT.getMessage()));
    }

    @Tag(name = "샘플")
    interface SampleApiDocs {

        @Operation(summary = "샘플 생성")
        @ApiSuccess(value = CommonSuccessCode.class, codes = "CREATED")
        @ApiException(value = CommonErrorCode.class, codes = {"INVALID_INPUT", "CONFLICT"})
        SuccessResponse<Void> create(@Positive Long id);
    }

    @RestController
    static class SampleDocsController implements SampleApiDocs {

        @Override
        @PostMapping("/docs-samples/{id}")
        @ResponseStatus(HttpStatus.CREATED)
        public SuccessResponse<Void> create(@PathVariable Long id) {
            return SuccessResponse.of(CommonSuccessCode.CREATED);
        }
    }
}
