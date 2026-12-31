package net.microfalx.bootstrap.restapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import static net.microfalx.lang.StringUtils.addEndSlash;
import static net.microfalx.lang.StringUtils.addStartSlash;

@Configuration
@PropertySource("classpath:swagger.properties")
public class RestApiConfiguration {

    @Autowired private RestApiProperties properties;

    @Bean
    public OpenAPI appOpenAPI() {
        OpenAPI api = new OpenAPI().info(getInfo());
        api.components(getComponents());
        return api;
    }

    @Bean
    public GroupedOpenApi publicApi() {
        GroupedOpenApi.Builder builder = GroupedOpenApi.builder().group(properties.getVersion())
                .packagesToScan(properties.getPackagesToScan()).pathsToMatch(properties.getPathsToMatch())
                .displayName(properties.getName() + " " + properties.getVersion());
        return builder.build();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity httpSecurity, ApiCredentialService credentialService) throws Exception {
        httpSecurity = httpSecurity.securityMatcher(addMatchAll("api"));
        updateOther(httpSecurity);
        updateSecurity(httpSecurity, credentialService);
        updateExceptionHandling(httpSecurity);
        return httpSecurity.build();
    }

    private Info getInfo() {
        return new Info().title(properties.getName()).version(properties.getVersion())
                .description(properties.getDescription());
    }

    private Components getComponents() {
        Components components = new Components();
        components.addSecuritySchemes("bearer", new SecurityScheme().type(SecurityScheme.Type.HTTP)
                .scheme("bearer").bearerFormat("Opaque"));
        components.addSecuritySchemes("apiKey", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .scheme("apiKey"));
        return components;
    }

    private void updateOther(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.csrf(AbstractHttpConfigurer::disable);
        httpSecurity.cors(Customizer.withDefaults());
    }

    private void updateSecurity(HttpSecurity httpSecurity, ApiCredentialService credentialService) throws Exception {
        httpSecurity.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        httpSecurity.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        httpSecurity.addFilterBefore(new ApiKeyOrBearerFilter(credentialService),
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
    }

    private void updateExceptionHandling(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.exceptionHandling(e -> e
                .authenticationEntryPoint(new RestApiAuthenticationEntryPoint())
                .accessDeniedHandler(new RestApiAccessDeniedHandler())
        );
    }

    private String addMatchAll(String path) {
        return addMatchAll(path, true);
    }

    private String addMatchAll(String path, boolean matchSubPaths) {
        String result = addStartSlash(path);
        if (matchSubPaths) result = addEndSlash(result);
        return result + "**";
    }

}
