package org.auth.auth_backend.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.*;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Gen-Auth APIs",
                version = "1.0",
                description = "Generic Authentication application Backend Service",
                contact = @Contact(
                        name = "Gen-Auth By DSaiyan",
                        url = "github.com/dsaiyan/gen-auth",
                        email = "support@genauthteam.com"
                ),
                license = @License(
                        name = "MIT License",
                        url = "https://opensource.org/licenses/MIT"
                ),
                summary = "This Authentication Service provides a centralized, " +
                        "stateless solution for managing user identities and securing" +
                        " API resources. Using industry-standard protocols like " +
                        "OAuth 2.0 and JWT, it enables secure registration, login " +
                        "and token-based authorization. All requests are served over " +
                        "HTTPS to ensure data integrity and prevent unauthorized access."
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth"),
                @SecurityRequirement(name = "Oauth2Auth")
        }
)
@SecuritySchemes(
        {
                @SecurityScheme(
                        name = "bearerAuth",
                        type = SecuritySchemeType.HTTP,
                        description = "This is a Bearer token authentication scheme. " +
                                "Clients should include the JWT token in the Authorization header " +
                                "as follows: 'Authorization: Bearer {token}'",
                        scheme = "bearer",
                        bearerFormat = "JWT",
                        in = SecuritySchemeIn.HEADER
                ),
                @SecurityScheme(
                        name = "Oauth2Auth",
                        type = SecuritySchemeType.OAUTH2,
                        description = "This is an OAuth 2.0 authentication scheme. " +
                                "Clients will be redirected to the respected Auth provider for " +
                                "after providing the credentials and granting permissions. " +
                                "After successful authentication, the client will receive an access token " +
                                "from this auth service which can be used to access protected resources.",
                        scheme = "oauth2",
                        flows = @OAuthFlows(
                                authorizationCode = @OAuthFlow(
                                        authorizationUrl = "${{base.url}}/oauth2/authorize/google",
                                        scopes = {
                                                @OAuthScope(name = "read", description = "Grants read access to protected resources."),
                                                @OAuthScope(name = "write", description = "Grants write access to protected resources.")
                                        }
                                )
                        )
                )
        }
)
public class ApiDocConfig {

}
