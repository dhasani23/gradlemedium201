package com.gradlemedium201.webservices.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RestController;

import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Configuration class for Swagger/OpenAPI documentation.
 * Provides API documentation and an interactive testing interface for the REST APIs.
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    // API information constants
    private final String apiTitle = "GradleMedium201 E-Commerce API";
    private final String apiDescription = "RESTful web services for e-commerce operations including customer management, " +
            "product catalog, shopping cart, orders, and payment processing";
    private final String apiVersion = "1.0.0";

    /**
     * Configures the Swagger Docket bean for API documentation.
     * 
     * @return a configured Docket instance
     */
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .select()
                .apis(RequestHandlerSelectors.withClassAnnotation(RestController.class))
                .paths(PathSelectors.any())
                .build()
                .apiInfo(apiInfo())
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    /**
     * Configures API information to be displayed in the Swagger UI.
     * 
     * @return ApiInfo object containing API documentation details
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title(apiTitle)
                .description(apiDescription)
                .version(apiVersion)
                .contact(new Contact("GradleMedium201 Team", "https://www.gradlemedium201.com", "api@gradlemedium201.com"))
                .license("Apache 2.0")
                .licenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html")
                .build();
    }

    /**
     * Configures security schemes for API documentation.
     * Primarily sets up JWT Authentication via Authorization header.
     * 
     * @return List of SecurityScheme objects
     */
    private List<SecurityScheme> securitySchemes() {
        // Define JWT as an API key that's passed in the Authorization header
        ApiKey apiKey = new ApiKey("JWT", HttpHeaders.AUTHORIZATION, "header");
        return Collections.singletonList(apiKey);
    }

    /**
     * Configures security contexts for API documentation.
     * Specifies which endpoints require security and how they should be secured.
     * 
     * @return List of SecurityContext objects
     */
    private List<SecurityContext> securityContexts() {
        // Define security requirements for all paths except auth endpoints
        SecurityContext securityContext = SecurityContext.builder()
                .securityReferences(defaultAuth())
                .forPaths(path -> !path.startsWith("/api/v1/auth/") && 
                                  !path.equals("/api/v1/health") && 
                                  !path.equals("/api/v1/status"))
                .build();
        return Collections.singletonList(securityContext);
    }

    /**
     * Helper method to create default security references.
     * 
     * @return List of SecurityReference objects
     */
    private List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[]{authorizationScope};
        return Collections.singletonList(new SecurityReference("JWT", authorizationScopes));
    }
}