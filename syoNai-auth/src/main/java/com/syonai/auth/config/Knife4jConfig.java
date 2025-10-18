package com.syonai.auth.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j配置类
 *
 * @author lyq
 * @date 2024-07-15
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("syoNai认证授权系统API文档")
                        .description("基于Sa-Token的认证授权系统，提供用户、角色、权限、组织、职位等管理功能")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("lyq")
                                .email("lyq@syonai.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .externalDocs(new ExternalDocumentation()
                        .description("syoNai项目文档")
                        .url("https://docs.syonai.com"));
    }
}