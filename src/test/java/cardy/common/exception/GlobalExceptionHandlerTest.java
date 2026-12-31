package cardy.common.exception;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cardy.common.code.CommonSuccessCode;
import cardy.common.code.ErrorCode;
import cardy.common.code.HttpStatusCode;
import cardy.common.response.SuccessResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(GlobalExceptionHandlerTest.SampleController.class)
@Import(GlobalExceptionHandlerTest.SampleController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("비즈니스 예외는 에러 코드의 상태와 공통 실패 형식으로 응답한다")
    void businessException() throws Exception {
        mockMvc.perform(get("/samples/business"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("SAMPLE-001"))
                .andExpect(jsonPath("$.message").value("이미 처리된 요청입니다"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.path").value("/samples/business"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @DisplayName("비즈니스 예외의 data는 응답의 data에 실린다")
    void businessExceptionWithData() throws Exception {
        mockMvc.perform(get("/samples/business-data"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SAMPLE-001"))
                .andExpect(jsonPath("$.data.remainingCount").value(3));
    }

    @Test
    @DisplayName("요청 본문 검증 실패는 400과 필드 오류 목록으로 응답한다")
    void validationFailure() throws Exception {
        mockMvc.perform(post("/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-400"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].rejectedValue").value(""))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].reason").exists());
    }

    @Test
    @DisplayName("민감한 필드는 검증에 실패한 값을 응답에 돌려주지 않는다")
    void validationFailureHidesSensitiveValue() throws Exception {
        mockMvc.perform(post("/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"cardy\",\"password\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[0].rejectedValue").doesNotExist());
    }

    @Test
    @DisplayName("읽을 수 없는 요청 본문은 400으로 응답하고 파서 메시지를 노출하지 않는다")
    void unreadableBody() throws Exception {
        mockMvc.perform(post("/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-400"))
                .andExpect(jsonPath("$.message").value("잘못된 요청입니다"));
    }

    @Test
    @DisplayName("경로 변수 타입 불일치는 400으로 응답한다")
    void typeMismatch() throws Exception {
        mockMvc.perform(get("/samples/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON-400"));
    }

    @Test
    @DisplayName("없는 경로는 404로 응답한다")
    void notFound() throws Exception {
        mockMvc.perform(get("/no-such-path"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMMON-404"))
                .andExpect(jsonPath("$.path").value("/no-such-path"));
    }

    @Test
    @DisplayName("허용하지 않는 메서드는 405와 Allow 헤더로 응답한다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(post("/samples/business"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("GET")))
                .andExpect(jsonPath("$.code").value("COMMON-405"));
    }

    @Test
    @DisplayName("지원하지 않는 Content-Type은 415로 응답한다")
    void unsupportedMediaType() throws Exception {
        mockMvc.perform(post("/samples")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("COMMON-415"));
    }

    @Test
    @DisplayName("처리하지 못한 예외는 500으로 응답하고 예외 메시지를 노출하지 않는다")
    void unexpectedException() throws Exception {
        mockMvc.perform(get("/samples/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("COMMON-500"))
                .andExpect(jsonPath("$.message").value("서버 오류입니다"))
                .andExpect(content().string(not(containsString("내부 사정"))));
    }

    @Test
    @DisplayName("성공 응답은 data가 없어도 data 필드를 포함한다")
    void successResponse() throws Exception {
        mockMvc.perform(get("/samples/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("COMMON-200"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(content().string(containsString("\"data\":null")));
    }

    @Getter
    @RequiredArgsConstructor
    enum SampleErrorCode implements ErrorCode {

        ALREADY_PROCESSED(HttpStatusCode.CONFLICT, "SAMPLE-001", "이미 처리된 요청입니다", Level.INFO);

        private final int status;
        private final String code;
        private final String message;
        private final Level logLevel;
    }

    record SampleRequest(@NotBlank String name, @NotBlank String password) {
    }

    record SampleData(int remainingCount) {
    }

    @RestController
    @RequestMapping("/samples")
    static class SampleController {

        @GetMapping("/business")
        void business() {
            throw new BusinessException(SampleErrorCode.ALREADY_PROCESSED);
        }

        @GetMapping("/business-data")
        void businessData() {
            throw new BusinessException(SampleErrorCode.ALREADY_PROCESSED, new SampleData(3));
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException("내부 사정");
        }

        @GetMapping("/{id}")
        SuccessResponse<Void> get(@PathVariable Long id) {
            return SuccessResponse.of(CommonSuccessCode.OK);
        }

        @PostMapping
        SuccessResponse<Void> create(@Valid @RequestBody SampleRequest request) {
            return SuccessResponse.of(CommonSuccessCode.CREATED);
        }
    }
}
