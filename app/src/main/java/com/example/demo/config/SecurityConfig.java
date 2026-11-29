package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Securityの設定（ガイド 第8章）。
 * <p>
 * フィルターチェーンを2本に分けている。
 * <ol>
 *   <li>/api/** 用：Basic認証・セッションなし・CSRF無効（APIはCSRFトークンを送らないため）</li>
 *   <li>画面用：フォームログイン・CSRF有効・/admin/** は ADMIN のみ</li>
 * </ol>
 * 学習用にユーザーをメモリ上に持つ。実案件では UserDetailsService をDBから読む実装に差し替える
 * （ガイドの LoginUserService を参照）。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // @PreAuthorize を使えるようにする
public class SecurityConfig {

    /** REST API用のチェーン（先に評価される）。 */
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/hello").permitAll() // 誰でもOK
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults())          // 未認証なら 401
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /** 画面用のチェーン。 */
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/error").permitAll() // 誰でもOK
                .requestMatchers("/admin/**").hasRole("ADMIN")     // 管理者のみ
                .anyRequest().authenticated()                      // それ以外はログイン必須
            )
            .formLogin(form -> form.defaultSuccessUrl("/patients", true)) // Spring標準のログイン画面
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        // CSRF対策はデフォルトで有効（Thymeleafの th:action が自動でトークンを埋め込む）
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // パスワードは必ずハッシュ化して保存
    }

    /** 学習用ユーザー（user/password, admin/admin）。本番では絶対に使わない。 */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        var user = User.withUsername("user")
                .password(encoder.encode("password"))
                .roles("USER")
                .build();
        var admin = User.withUsername("admin")
                .password(encoder.encode("admin"))
                .roles("USER", "ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }
}
