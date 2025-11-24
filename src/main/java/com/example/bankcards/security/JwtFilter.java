package com.example.bankcards.security;

import com.example.bankcards.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Фильтр JWT-аутентификации, выполняющийся один раз на каждый HTTP-запрос.
 * <p>
 * Извлекает токен из заголовка <b>Authorization</b>, валидирует его и,
 * если он корректен, загружает информацию о пользователе и устанавливает
 * соответствующую аутентификацию в {@link SecurityContextHolder}.
 * </p>
 *
 * <p>
 * Фильтр пропускает отдельные публичные пути, указанные в {@link #IGNORED_PREFIXES},
 * например Swagger-документацию, actuator и эндпоинты аутентификации.
 * </p>
 */
public class JwtFilter extends OncePerRequestFilter {

    /** Утилита для работы с JWT (генерация, проверка, извлечение информации). */
    private final JwtUtil jwtUtil;

    /** Сервис загрузки пользователей по username. */
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * Список URL-префиксов, которые фильтр пропускает без проверки JWT.
     */
    private static final List<String> IGNORED_PREFIXES = List.of(
            "/swagger-ui",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/webjars",
            "/actuator",
            "/api/auth"
    );

    /**
     * Создаёт новый экземпляр JWT-фильтра.
     *
     * @param jwtUtil утилита для работы с JWT
     * @param uds сервис загрузки пользовательских данных
     */
    public JwtFilter(JwtUtil jwtUtil, UserDetailsServiceImpl uds) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = uds;
    }

    /**
     * Основная логика фильтра:
     * <ul>
     *     <li>проверка, относится ли путь к публичным и должен ли быть пропущен;</li>
     *     <li>извлечение токена из заголовка Authorization;</li>
     *     <li>валидация JWT;</li>
     *     <li>загрузка пользователя и установка аутентификации;</li>
     *     <li>передача запроса дальше по цепочке.</li>
     * </ul>
     *
     * @param request  входящий HTTP-запрос
     * @param response HTTP-ответ
     * @param chain    фильтрационная цепочка
     * @throws ServletException при ошибке сервлета
     * @throws IOException      при ошибке ввода-вывода
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Если публичный путь — пропускаем проверку

        if (path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/actuator")
                || path.startsWith("/api/auth")
                || path.startsWith("/webjars")) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");

        // Проверяем заголовок Authorization
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // Лог для отладки
                    System.out.println("Authorities: " + userDetails.getAuthorities());

                    // Устанавливаем аутентификацию
                    var auth = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities() // тут должны быть ROLE_ADMIN и ROLE_USER
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ex) {
                // Если токен недействителен — просто не устанавливаем auth, вернется 401 при доступе к защищённым endpoint
            }
        }
        chain.doFilter(request, response);
    }
}
