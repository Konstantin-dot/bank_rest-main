package com.example.bankcards.entity;

import jakarta.persistence.*;

/**
 * Сущность роли пользователя в системе.
 * <p>
 * Роль определяет права доступа пользователя (например, {@code ROLE_ADMIN} или {@code ROLE_USER}).
 * Каждая роль имеет уникальное имя и идентификатор.
 * </p>
 */
@Entity
@Table(name = "roles")
public class Role {

    /** Уникальный идентификатор роли. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Уникальное имя роли (например, "ROLE_ADMIN" или "ROLE_USER"). */
    @Column(unique = true, nullable = false)
    private String name; // ROLE_ADMIN or ROLE_USER

    /** Конструктор по умолчанию. */
    public Role() {

    }

    /**
     * Конструктор с именем роли.
     * @param name имя роли
     */
    public Role(String name) {
        this.name = name;
    }

    /** @return уникальный идентификатор роли */
    public Long getId() {
        return id;
    }

    /** Устанавливает уникальный идентификатор роли.
     * @param id идентификатор роли
     */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return имя роли */
    public String getName() {
        return name;
    }

    /** Устанавливает имя роли.
     * @param name имя роли
     */
    public void setName(String name) {
        this.name = name;
    }
}
