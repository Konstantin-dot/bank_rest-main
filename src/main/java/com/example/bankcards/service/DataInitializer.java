package com.example.bankcards.service;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Инициализатор данных, автоматически выполняемый при старте приложения.
 * <p>
 * Отвечает за создание базовых ролей ({@code ROLE_ADMIN} и {@code ROLE_USER})
 * и пользователя-администратора, если они отсутствуют в базе.
 * </p>
 *
 * <p>
 * Используется для первичной настройки системы — например,
 * чтобы можно было сразу войти под администратором.
 * </p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    /**
     * Создаёт инициализатор с необходимыми репозиториями и кодировщиком паролей.
     *
     * @param roleRepo репозиторий для работы с ролями
     * @param userRepo репозиторий пользователей
     * @param encoder  кодировщик паролей для сохранения защищённого пароля администратора
     */
    public DataInitializer(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder encoder) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    /**
     * Выполняется автоматически после запуска приложения.
     * <ul>
     *     <li>создаёт роли {@code ROLE_ADMIN} и {@code ROLE_USER}, если они отсутствуют;</li>
     *     <li>создаёт пользователя {@code admin} с паролем {@code Admin123!}, если он не найден;</li>
     *     <li>назначает пользователю обе роли.</li>
     * </ul>
     *
     * @param args аргументы командной строки
     */
    @Override
    public void run(String... args) {
        Role admin = roleRepo.findByName("ROLE_ADMIN").orElseGet(() -> roleRepo.save(new Role("ROLE_ADMIN")));
        Role user = roleRepo.findByName("ROLE_USER").orElseGet(() -> roleRepo.save(new Role("ROLE_USER")));

        // создаём admin если нет
        if (userRepo.findByUsername("admin").isEmpty()) {
            User u = new User();
            u.setUsername("admin");
            u.setPassword(encoder.encode("Admin123!")); // default password
            u.setRoles(Set.of(admin, user));
            userRepo.save(u);
            System.out.println("Seeded admin/admin (пароль Admin123!)");
        }
    }
}
