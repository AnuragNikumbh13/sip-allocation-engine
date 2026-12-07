
package sip_allocation_engine.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SIP Allocation Engine API",
                version = "1.0.0",
                description = "REST APIs for mutual fund NAV management, SIP registration, and automated SIP allocation."
        )
)
public class OpenApiConfig {
}