package com.amberstudio.common.config;

import com.amberstudio.common.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开 API - 无需认证
                .requestMatchers("/api/public/**").permitAll()
                // 微信登录 - 无需认证
                .requestMatchers("/api/customer/auth/**").permitAll()
                // 后台登录 - 无需认证
                .requestMatchers("/api/auth/login", "/api/auth/refresh").permitAll()
                // 微信支付回调 - 无需认证
                .requestMatchers("/api/wechat/pay/notify").permitAll()
                // 健康检查
                .requestMatchers("/actuator/**").permitAll()
                // Spring Boot 错误页，避免业务异常被安全链二次改写成 403
                .requestMatchers("/error").permitAll()
                // OPTIONS 请求
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 客户端接口需要认证
                .requestMatchers("/api/customer/**").authenticated()
                // 其余后台接口
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

@Component
@RequiredArgsConstructor
class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                if (jwtUtil.isTokenValid(token)) {
                    Long userId = jwtUtil.getUserId(token);
                    String role = jwtUtil.getRole(token);

                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                    var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                            userId, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);

                    if ("CUSTOMER".equals(role)) {
                        String customerId = String.valueOf(userId);
                        // Spring MVC resolves @RequestHeader through header values, not only getHeader().
                        request = new jakarta.servlet.http.HttpServletRequestWrapper(request) {
                            @Override
                            public String getHeader(String name) {
                                if (isCustomerIdHeader(name)) {
                                    return customerId;
                                }
                                return super.getHeader(name);
                            }

                            @Override
                            public Enumeration<String> getHeaders(String name) {
                                if (isCustomerIdHeader(name)) {
                                    return Collections.enumeration(List.of(customerId));
                                }
                                return super.getHeaders(name);
                            }

                            @Override
                            public Enumeration<String> getHeaderNames() {
                                Enumeration<String> headerNames = super.getHeaderNames();
                                LinkedHashSet<String> names = new LinkedHashSet<>();
                                while (headerNames != null && headerNames.hasMoreElements()) {
                                    names.add(headerNames.nextElement());
                                }
                                names.add("X-Customer-Id");
                                return Collections.enumeration(names);
                            }

                            private boolean isCustomerIdHeader(String name) {
                                return "X-Customer-Id".equalsIgnoreCase(name);
                            }
                        };
                    }
                }
            } catch (Exception ignored) {
                // 无效 token，不设置认证，后续会被拒绝
            }
        }

        // 使用 potentially wrapped request 继续过滤链
        filterChain.doFilter(request, response);
    }
}
