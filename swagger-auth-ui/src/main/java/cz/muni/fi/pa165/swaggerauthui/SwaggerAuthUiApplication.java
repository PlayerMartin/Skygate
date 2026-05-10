package cz.muni.fi.pa165.swaggerauthui;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SwaggerAuthUiApplication {

    public static final String SECURITY_SCHEME_NAME = "MUNI";

    public static void main(String[] args) {
        SpringApplication.run(SwaggerAuthUiApplication.class, args);
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.OAUTH2)
                                .description("Get access token with OAuth 2 Authorization Code Grant")
                                .flows(new OAuthFlows()
                                        .authorizationCode(new OAuthFlow()
                                                .authorizationUrl("https://id.muni.cz/oidc/authorize")
                                                .tokenUrl("https://id.muni.cz/oidc/token")
                                                .scopes(new Scopes()
                                                        .addString("openid", "get user identifier")
                                                        .addString("test_read", "read permissions")
                                                        .addString("test_write", "write permissions")
                                                )
                                        )
                                )
                )
        ).addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}

@io.swagger.v3.oas.annotations.tags.Tag(name = "Token Extractor", description = "Utility to easily extract your OAuth2 Bearer token")
@org.springframework.web.bind.annotation.RestController
class TokenExtractorController {

    @io.swagger.v3.oas.annotations.Operation(
            summary = "Get your raw Bearer token",
            description = "1. Click 'Authorize' at the top and log in.\n2. Click 'Try it out' then 'Execute' here.\n3. Copy the token from the Response Body below!"
    )
    @org.springframework.web.bind.annotation.GetMapping("/api/extract-token")
    public String extractToken(
            @org.springframework.web.bind.annotation.RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return "Error: No Bearer token found in the request. Did you click 'Authorize' and log in first?";
        }
        
        return authHeader.substring(7);
    }
}
