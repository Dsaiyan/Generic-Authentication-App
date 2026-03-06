package org.auth.auth_backend.configs;

import java.util.Arrays;
import java.util.List;

import org.auth.auth_backend.oauth.OAuth2AuthenticationFailureHandler;
import org.auth.auth_backend.oauth.OAuth2AuthenticationSuccessHandler;
import org.auth.auth_backend.security.JwtAuthenticationEntryPoint;
import org.auth.auth_backend.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2AuthenticationSuccessHandler oAuth2SuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2FailureHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity,
            JwtAuthenticationEntryPoint authenticationEntryPoint){


        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                // If frontend and backend are on different domains (e.g., localhost:3000 vs localhost:8080),
                // ensure setAllowCredentials(true) is enabled in CorsConfiguration.
                // Otherwise, the browser will block the cookies
                .cors(Customizer.withDefaults())
                .sessionManagement(
                        session ->
                                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests((authorize)-> authorize
                        .requestMatchers(AppConfig.PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception->
                        exception.authenticationEntryPoint(authenticationEntryPoint)
                        // add accessDeniedHandler for forbidden access
                )


                // Configure OAuth2 Login
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2SuccessHandler)
                        .failureHandler(oAuth2FailureHandler)
                )

                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        ;
        return httpSecurity.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
        @Value("${app.cors.allowed-origins}") String allowedOrigins
    ){
        String[] allowedUrls = allowedOrigins.trim().split(",");

        var configuration = new CorsConfiguration() ;
        configuration.setAllowedOrigins(Arrays.asList(allowedUrls));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
