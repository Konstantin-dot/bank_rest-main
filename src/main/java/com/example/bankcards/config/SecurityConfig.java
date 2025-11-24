package com.example.bankcards.config;

import com.example.bankcards.security.JwtFilter;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Конфигурация безопасности приложения на основе Spring Security.
 * <p>
 * Включает:
 * <ul>
 *     <li>JWT-аутентификацию</li>
 *     <li>Настройку CORS</li>
 *     <li>Отключение CSRF для REST API</li>
 *     <li>Регистрацию фильтра {@link JwtFilter}</li>
 *     <li>Разрешения на основе ролей</li>
 * </ul>
 * </p>
 */
@Configuration
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * Конструктор конфигурации безопасности.
     *
     * @param jwtUtil утилита для генерации и проверки JWT
     * @param userDetailsService сервис загрузки пользователей для аутентификации
     */
    public SecurityConfig(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Регистрирует фильтр JWT, который перехватывает запросы и извлекает токен
     * из заголовка Authorization.
     *
     * @return экземпляр {@link JwtFilter}
     */
    @Bean
    public JwtFilter jwtFilter() {
        return new JwtFilter(jwtUtil, userDetailsService);
    }

    /**
     * Бин кодировщика паролей, основанный на BCrypt.
     * <p>
     * Используется при создании пользователей и проверке паролей.
     *
     * @return настроенный {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Предоставляет {@link AuthenticationManager}, который требуется
     * для выполнения аутентификации в AuthController.
     *
     * @param configuration конфигурация аутентификации Spring
     * @return экземпляр {@link AuthenticationManager}
     * @throws Exception если менеджер не может быть создан
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * CORS-конфигурация для разрешения запросов с фронтенда
     * (по умолчанию — http://localhost:9000).
     *
     * @return источник CORS-настроек
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:9000")); // или "*" для теста
        configuration.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Основная конфигурация Spring Security.
     * <p>
     * Настраивает:
     * <ul>
     *     <li>Отключение CSRF</li>
     *     <li>Разрешения маршрутов (public/admin/authenticated)</li>
     *     <li>CORS</li>
     *     <li>Регистрацию JWT-фильтра</li>
     *     <li>Отключение HTTP Basic</li>
     * </ul>
     * </p>
     *
     * @param http объект {@link HttpSecurity} для построения цепочки фильтров
     * @return готовая цепочка фильтров Spring Security
     * @throws Exception если конфигурация не может быть применена
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // Отключение CSRF для REST API
        http
                .csrf(csrf -> csrf.disable());

        // Подключаем CORS
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()));

        // Настройка разрешений
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/v3/api-docs/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                .requestMatchers("/webjars/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN") // проверка на роль
                .anyRequest().authenticated()
        );

        // Добавление JWT фильтра
        http.addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

        // Отключение HTTP Basic
        http.httpBasic(b -> b.disable());

        return http.build();
    }
}

