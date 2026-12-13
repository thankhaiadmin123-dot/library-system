package vn.edu.ictu.library.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

import vn.edu.ictu.library.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * API sử dụng JWT stateless qua Authorization header,
     * không xác thực bằng cookie hoặc HTTP session.
     *
     * Việc vô hiệu hóa CSRF được đánh giá theo kiến trúc
     * xác thực hiện tại, không áp dụng cho hệ thống
     * sử dụng cookie-based authentication.
     *
     * Kiểm thử hồi quy:
     * SecurityApiIT
     * .crossSiteForm_cookieTokenWithoutAuthorization_returns401()
     *
     * Cần đánh giá lại ngoại lệ nếu thay đổi cơ chế xác thực.
     */
    @Bean
    @SuppressWarnings("java:S4502")
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtService jwtService,
            UserRepository users
    ) throws Exception {

        http

            // API stateless sử dụng JWT trong Authorization header.
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(s -> s
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // Phân quyền truy cập API.
            .authorizeHttpRequests(a -> a

                // Các đường dẫn công khai.
                .requestMatchers(
                    "/api/auth/**",
                    "/actuator/health",
                    "/error",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()

                // Ảnh bìa sách được truy cập công khai.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/books/*/cover"
                ).permitAll()

                // Người dùng đăng nhập được tìm kiếm và xem sách.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/books",
                    "/api/books/**"
                ).authenticated()

                // Chỉ Admin và Librarian được quản lý sách.
                .requestMatchers(
                    "/api/books/**"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Thông tin tài khoản hiện tại.
                .requestMatchers(
                    "/api/users/me"
                ).authenticated()

                // Quản lý người dùng.
                .requestMatchers(
                    "/api/users/**"
                ).hasRole("ADMIN")

                // Danh sách phiếu mượn toàn hệ thống.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/loans"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Các API còn lại yêu cầu đăng nhập.
                .anyRequest().authenticated()
            )

            // Trả về HTTP 401 nếu chưa xác thực.
            .exceptionHandling(e -> e
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(
                        HttpStatus.UNAUTHORIZED
                    )
                )
            )

            // SECURITY HEADERS
            .headers(h -> h

                .contentSecurityPolicy(c -> c
                    .policyDirectives(
                        "default-src 'none'; "
                        + "object-src 'none'; "
                        + "base-uri 'none'; "
                        + "form-action 'none'; "
                        + "frame-ancestors 'none'"
                    )
                )

                .frameOptions(f -> f.deny())

                .referrerPolicy(r -> r.policy(
                    ReferrerPolicyHeaderWriter
                        .ReferrerPolicy.NO_REFERRER
                ))

                .addHeaderWriter(
                    new StaticHeadersWriter(
                        "Permissions-Policy",
                        "camera=(), microphone=(), "
                        + "geolocation=(), payment=(), usb=()"
                    )
                )

                .addHeaderWriter(
                    new StaticHeadersWriter(
                        "Cross-Origin-Opener-Policy",
                        "same-origin"
                    )
                )

                .addHeaderWriter(
                    new StaticHeadersWriter(
                        "Cross-Origin-Embedder-Policy",
                        "require-corp"
                    )
                )

                .addHeaderWriter(
                    new StaticHeadersWriter(
                        "Cross-Origin-Resource-Policy",
                        "same-origin"
                    )
                )
            )

            // Bộ lọc kiểm tra JWT.
            .addFilterBefore(
                new JwtAuthFilter(jwtService, users),
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}