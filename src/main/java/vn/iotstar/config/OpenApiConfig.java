package vn.iotstar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BaiTap08 - RESTful API (Category & Product)")
                        .version("1.0.0")
                        .description("RESTful API CRUD cho bảng Category và Product trên Spring Boot 3 tích hợp Swagger 3 & AJAX")
                        .contact(new Contact().name("HCMUTE - WEBPR330479")));
    }
}
