package com.example.bankcards.repository;

import com.example.bankcards.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Репозиторий для работы с сущностями {@link Role}.
 * <p>
 * Предоставляет базовые CRUD-операции и метод поиска роли по имени.
 * </p>
 */
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Ищет роль по её уникальному имени.
     *
     * @param name имя роли (например, "ROLE_ADMIN")
     * @return {@link Optional}, содержащий найденную роль,
     *         либо пустой, если роль не найдена
     */
    Optional<Role> findByName(String name);
}
