package com.example.bookstore.config;

import com.example.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder; // Inject từ PasswordConfig
    // =========================================================
    // Bean mã hóa mật khẩu BCrypt
    // BCrypt tự động thêm salt, rất an toàn
    // =========================================================
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }

    // =========================================================
    // DaoAuthenticationProvider kết nối UserDetailsService
    // với PasswordEncoder để xác thực login
    // =========================================================
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userService);
//        provider.setPasswordEncoder(passwordEncoder());
        // Sử dụng passwordEncoder đã được inject
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    // =========================================================
    // SecurityFilterChain: Định nghĩa toàn bộ luật bảo mật
    // =========================================================
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Cấu hình phân quyền URL
                .authorizeHttpRequests(auth -> auth
                        // Ai cũng truy cập được (public)
                        .requestMatchers("/", "/books", "/books/search",
                                "/auth/**", "/css/**", "/js/**",
                                "/uploads/**", "/images/**").permitAll()

                        // Chỉ ADMIN mới vào được /admin/**
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Chỉ USER đăng nhập mới vào được giỏ hàng, đơn hàng
                        .requestMatchers("/cart/**", "/order/**", "/ai/**").hasAnyRole("USER", "ADMIN")

                        // Còn lại phải đăng nhập
                        .anyRequest().authenticated()
                )

                // Cấu hình trang đăng nhập tùy chỉnh
                .formLogin(form -> form
                        .loginPage("/auth/login")           // URL trang login
                        .loginProcessingUrl("/auth/login")  // URL Spring Security xử lý form login
                        .defaultSuccessUrl("/books", true)  // Sau login thành công → đến /books
                        .failureUrl("/auth/login?error")    // Login thất bại → báo lỗi
                        .permitAll()
                )

                // Cấu hình logout
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .authenticationProvider(authenticationProvider());

        return http.build();
    }
}