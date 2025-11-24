package com.example.bankcards.service;

import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Реализация {@link UserDetailsService}, используемая Spring Security
 * для загрузки данных пользователя во время аутентификации.
 * <p>
 * Получает пользователя из базы данных по имени, преобразует его роли
 * в формат {@link SimpleGrantedAuthority}, и возвращает объект
 * {@link org.springframework.security.core.userdetails.User},
 * который используется механизмом безопасности.
 * </p>
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repo;

    /**
     * Создаёт сервис загрузки пользователей.
     *
     * @param repo репозиторий, обеспечивающий доступ к данным пользователей
     */
    public UserDetailsServiceImpl(UserRepository repo) {
        this.repo = repo;
    }

    /**
     * Загружает пользователя по имени для выполнения аутентификации.
     *
     * @param username имя пользователя
     * @return объект {@link UserDetails}, содержащий имя, пароль и список ролей
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var authorities = u.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority(r.getName())) // должно быть "ROLE_ADMIN"
                .collect(Collectors.toList());
        return new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(), authorities);
    }

}
