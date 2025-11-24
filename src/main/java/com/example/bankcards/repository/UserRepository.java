package com.example.bankcards.repository;

import com.example.bankcards.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Репозиторий для работы с сущностями {@link User}.
 * <p>
 * Предоставляет стандартные CRUD-операции
 * и метод поиска пользователя по имени.
 * </p>
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Ищет пользователя по его уникальному имени.
     *
     * @param username имя пользователя
     * @return {@link Optional}, содержащий найденного пользователя,
     *         либо пустой, если пользователь не найден
     */
    Optional<User> findByUsername(String username);
}
