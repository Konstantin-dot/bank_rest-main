package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthRequest;
import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * REST-контроллер для аутентификации и регистрации пользователей.
 * <p>
 * Предоставляет публичные эндпоинты для логина и регистрации.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    /**
     * Конструктор контроллера.
     *
     * @param authManager менеджер аутентификации
     * @param jwtUtil утилита для работы с JWT
     * @param userRepo репозиторий пользователей
     * @param encoder кодировщик паролей
     */
    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, UserRepository userRepo, PasswordEncoder encoder) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    /**
     * Логин пользователя.
     * <p>
     * Проверяет введённые учётные данные и возвращает JWT-токен при успешной аутентификации.
     *
     * @param req объект с именем пользователя и паролем
     * @return JWT-токен или 401 при неверных учётных данных
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
            String token = jwtUtil.generateToken(req.getUsername());
            return ResponseEntity.ok(new AuthResponse(token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    /**
     * Регистрация нового пользователя.
     * <p>
     * Создаёт нового пользователя с указанным именем и паролем, если имя пользователя ещё не существует.
     *
     * @param req объект с именем пользователя и паролем
     * @return сообщение о результате регистрации или ошибка 400, если имя уже занято
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        if (userRepo.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username exists");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(encoder.encode(req.getPassword()));
        userRepo.save(u);
        return ResponseEntity.ok("Registered");
    }
}


