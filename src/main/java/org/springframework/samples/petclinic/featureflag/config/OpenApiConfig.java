package org.springframework.samples.petclinic.featureflag.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI featureFlagOpenAPI() {
		return new OpenAPI().info(new Info().title("Feature Flag Management API")
			.description(
					"API for managing feature flags with support for gradual rollouts, A/B testing, and user-specific targeting. "
							+ "Use this API to:\n\n"
							+ "- **Create and manage feature flags** - Define new features that can be toggled on/off\n"
							+ "- **Gradual rollouts** - Control the percentage of users who see a feature\n"
							+ "- **User targeting** - Whitelist or blacklist specific users\n"
							+ "- **Evaluate flags** - Check if a feature should be enabled for a specific user\n"
							+ "- **Global kill switch** - Instantly disable features for all users\n\n"
							+ "**Quick Start:**\n" + "1. Create a feature flag using POST /api/feature-flags\n"
							+ "2. Enable/disable it using PUT /api/feature-flags/{id}\n"
							+ "3. Evaluate it for users using GET /api/feature-flags/evaluate")
			.version("1.0.0")
			.contact(new Contact().name("Pet Clinic Development Team").email("support@petclinic.example.com"))
			.license(new License().name("Apache License 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
			.servers(List.of(new Server().url("http://localhost:8080").description("Local development server")));
	}

}
