package com.gov.chengdu.config;

import com.gov.chengdu.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                .requestMatchers("/error", "/favicon.ico", "/uploads/**", "/files/**", "/sse/**").permitAll()
                // 政务公开前台公开访问（栏目、文章列表、文章详情、附件下载计数）
                .requestMatchers(HttpMethod.GET, "/cms/columns").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles/home").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles/top").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles/hot").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles/recommend").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/articles/carousel").permitAll()
                .requestMatchers(HttpMethod.GET, "/cms/article/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/cms/attachment/**").permitAll()
                // 政务服务事项公开访问
                .requestMatchers(HttpMethod.GET, "/service-item/**").permitAll()
                // 事项分类公开访问
                .requestMatchers(HttpMethod.GET, "/system/category/list").permitAll()
                // 公告公开访问
                .requestMatchers(HttpMethod.GET, "/system/notice/list").permitAll()
                // 区县列表公开访问（门户页需要）
                .requestMatchers(HttpMethod.GET, "/system/district/list").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
