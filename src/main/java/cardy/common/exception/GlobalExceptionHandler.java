package cardy.common.exception;

import cardy.common.code.CommonErrorCode;
import cardy.common.code.ErrorCode;
import cardy.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.event.Level;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 예외를 {@link ErrorResponse}로 바꾸는 일을 전담한다. Controller와 Service는 에러 응답을 직접 만들지 않는다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Set<String> SENSITIVE_FIELD_KEYWORDS =
            Set.of("token", "password", "secret", "verifier", "cardnumber", "cvc");

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e, HttpServletRequest request) {
        ErrorCode code = e.getErrorCode();
        logError(code, e);
        return ResponseEntity.status(code.getStatus())
                .body(ErrorResponse.of(code, request.getRequestURI(), e.getData()));
    }

    // 요청 본문 검증 실패 (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException e, HttpServletRequest request) {
        List<ErrorResponse.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> new ErrorResponse.FieldError(
                        fieldError.getField(),
                        safeRejectedValue(fieldError),
                        fieldError.getDefaultMessage()))
                .toList();
        return ResponseEntity.status(CommonErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.ofFieldErrors(CommonErrorCode.INVALID_INPUT, request.getRequestURI(), errors));
    }

    // 요청 본문을 읽지 못함 (깨진 JSON 등). 파서의 원본 메시지는 내부 구조가 드러나므로 응답에 넣지 않는다
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        return respond(CommonErrorCode.INVALID_INPUT, request);
    }

    // 경로·쿼리 파라미터 타입 불일치
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        return respond(CommonErrorCode.INVALID_INPUT, request);
    }

    // 필수 요청 파라미터 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException e, HttpServletRequest request) {
        return respond(CommonErrorCode.INVALID_INPUT, request);
    }

    // @RequestParam, @PathVariable에 직접 선언한 제약 위반
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleHandlerMethodValidation(
            HandlerMethodValidationException e, HttpServletRequest request) {
        return respond(CommonErrorCode.INVALID_INPUT, request);
    }

    // @Validated 기반 메서드 파라미터 제약 위반
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException e, HttpServletRequest request) {
        return respond(CommonErrorCode.INVALID_INPUT, request);
    }

    // 존재하지 않는 경로
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException e, HttpServletRequest request) {
        return respond(CommonErrorCode.NOT_FOUND, request);
    }

    // 지원하지 않는 HTTP 메서드. 허용하는 메서드를 Allow 헤더로 알린다
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(CommonErrorCode.METHOD_NOT_ALLOWED.getStatus());
        Set<HttpMethod> supportedMethods = e.getSupportedHttpMethods();
        if (supportedMethods != null && !supportedMethods.isEmpty()) {
            builder.allow(supportedMethods.toArray(HttpMethod[]::new));
        }
        return builder.body(ErrorResponse.of(CommonErrorCode.METHOD_NOT_ALLOWED, request.getRequestURI()));
    }

    // 지원하지 않는 Content-Type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        return respond(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE, request);
    }

    // 처리하지 못한 모든 예외
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e, HttpServletRequest request) {
        logError(CommonErrorCode.INTERNAL, e);
        return respond(CommonErrorCode.INTERNAL, request);
    }

    private ResponseEntity<ErrorResponse> respond(ErrorCode code, HttpServletRequest request) {
        return ResponseEntity.status(code.getStatus())
                .body(ErrorResponse.of(code, request.getRequestURI()));
    }

    /**
     * 검증에 실패한 값을 응답에 그대로 돌려주면 안 되는 필드는 값을 지운다.
     */
    private Object safeRejectedValue(FieldError error) {
        String field = error.getField().toLowerCase(Locale.ROOT);
        boolean sensitive = field.endsWith("code")
                || SENSITIVE_FIELD_KEYWORDS.stream().anyMatch(field::contains);
        return sensitive ? null : error.getRejectedValue();
    }

    private void logError(ErrorCode code, Exception exception) {
        Level level = code.getLogLevel();
        var event = log.atLevel(level);
        if (level == Level.ERROR) {
            event = event.setCause(exception);
        }
        event.log("요청 처리 실패: code={}, status={}, exception={}",
                code.getCode(), code.getStatus(), exception.getClass().getSimpleName());
    }
}
