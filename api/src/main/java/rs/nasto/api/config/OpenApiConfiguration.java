package rs.nasto.api.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.ServerBaseUrlCustomizer;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigParameters;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.providers.SpringWebProvider;
import org.springdoc.webflux.ui.SwaggerWelcomeWebFlux;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import static org.springdoc.core.utils.Constants.API_DOCS_URL;
import static org.springdoc.core.utils.Constants.SWAGGGER_CONFIG_FILE;
import static org.springframework.util.AntPathMatcher.DEFAULT_PATH_SEPARATOR;

@Configuration
@RequiredArgsConstructor
public class OpenApiConfiguration {

    @Value("${springdoc.context:}")
    private String context;

    @Bean
    public OpenApiCustomizer openApiInfoCustomizer() {
        return openApi -> openApi.info(new Info()
            .title("Profile service")
            .description("Nasto.rs.profile-service")
            .version("1.0.0")
            .contact(new Contact()
                .name("Spichkin Andrey")
                .email("dushasp2016@gmail.com"))
        );
    }

    @Bean
    public ServerBaseUrlCustomizer openApiBaseUrlCustomizer() {
        return serverBaseUrl -> serverBaseUrl + context;
    }

    @Bean
    @Primary
    public SwaggerUiConfigProperties swaggerUiConfig(SwaggerUiConfigProperties config, @Value(API_DOCS_URL) String apiDocUrl) {
        config.setUrl(context + apiDocUrl);
        config.setConfigUrl(config.getUrl() + DEFAULT_PATH_SEPARATOR + SWAGGGER_CONFIG_FILE);
        return config;
    }

    @Bean
    @Primary
    public SwaggerWelcomeWebFlux swaggerWelcome(
        SwaggerUiConfigProperties uiProperties,
        SwaggerUiConfigParameters uiParameters,
        SpringDocConfigProperties springDocProperties,
        SpringWebProvider webProvider
    ) {
        return new SwaggerWelcomeWebFlux(uiProperties, springDocProperties, uiParameters, webProvider) {
            @Override
            protected void calculateUiRootPath(StringBuilder... sbUrls) {
                super.calculateUiRootCommon(new StringBuilder().append(context), sbUrls);
            }
        };
    }

}
