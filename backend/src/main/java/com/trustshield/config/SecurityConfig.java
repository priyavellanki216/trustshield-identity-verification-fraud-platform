package com.trustshield.config;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception{return http.csrf(c->c.disable()).authorizeHttpRequests(a->a.requestMatchers("/api/health","/api/**","/swagger-ui/**","/v3/api-docs/**").permitAll().anyRequest().authenticated()).httpBasic(b->{}).build();}
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
}
