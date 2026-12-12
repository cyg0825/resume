package com.example.resume.config;

import com.example.resume.common.Result;
import com.example.resume.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import lombok.Generated;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer.AuthorizedUrl;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
   private final JwtAuthenticationFilter jwtAuthenticationFilter;
   private final ObjectMapper objectMapper = new ObjectMapper();

   @Bean
   public PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
   }

   @Bean
   public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      http.csrf(AbstractHttpConfigurer::disable)
         .cors(cors -> {
         })
         .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
         .authorizeHttpRequests(
            auth -> ((AuthorizedUrl)((AuthorizedUrl)((AuthorizedUrl)((AuthorizedUrl)((AuthorizedUrl)((AuthorizedUrl)((AuthorizedUrl)auth.requestMatchers(
                                       new String[]{"/favicon.ico", "/error", "/", "/index.html", "/favicon.svg", "/assets/**"}
                                    ))
                                    .permitAll()
                                    .requestMatchers(new String[]{"/api/auth/**", "/api/share/access", "/api/share/latest"}))
                                 .permitAll()
                                 .requestMatchers(new String[]{"/uploads/**"}))
                              .permitAll()
                              .requestMatchers(
                                 HttpMethod.GET,
                                 new String[]{
                                    "/api/profile", "/api/educations", "/api/experiences", "/api/skills", "/api/honors", "/api/portfolios", "/api/config"
                                 }
                              ))
                           .hasAnyRole(new String[]{"ADMIN", "VISITOR"})
                           .requestMatchers(HttpMethod.POST, new String[]{"/api/visit", "/api/ai/chat"}))
                        .hasAnyRole(new String[]{"ADMIN", "VISITOR"})
                        .requestMatchers(new String[]{"/api/admin/**"}))
                     .hasRole("ADMIN")
                     .anyRequest())
                  .denyAll()
         )
         .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
               response.setStatus(401);
               response.setContentType("application/json");
               response.setCharacterEncoding(StandardCharsets.UTF_8.name());
               response.getWriter().write(this.objectMapper.writeValueAsString(Result.error(401, "访问凭证无效或已过期，请通过专属链接重新打开")));
            }).accessDeniedHandler((request, response, accessDeniedException) -> {
               response.setStatus(403);
               response.setContentType("application/json");
               response.setCharacterEncoding(StandardCharsets.UTF_8.name());
               response.getWriter().write(this.objectMapper.writeValueAsString(Result.error(403, "没有访问权限")));
            }))
         .addFilterBefore(this.jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
      return (SecurityFilterChain)http.build();
   }

   @Generated
   public SecurityConfig(final JwtAuthenticationFilter jwtAuthenticationFilter) {
      this.jwtAuthenticationFilter = jwtAuthenticationFilter;
   }
}
