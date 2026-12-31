package cardy.common.config;

import cardy.common.swagger.ApiExceptionsOperationCustomizer;
import cardy.common.swagger.ApiSuccessOperationCustomizer;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cardy API")
                        .description("Cardy 서버 API 문서")
                        .version("v1"));
    }

    @Bean
    public GlobalOperationCustomizer apiSuccessOperationCustomizer() {
        return new ApiSuccessOperationCustomizer();
    }

    @Bean
    public GlobalOperationCustomizer apiExceptionsOperationCustomizer() {
        return new ApiExceptionsOperationCustomizer();
    }
}
