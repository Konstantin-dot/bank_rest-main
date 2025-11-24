package com.example.bankcards.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Сущность пользователя системы.
 * <p>
 * Пользователь имеет уникальное имя, пароль (BCrypt-зашифрованный) и набор ролей,
 * определяющих права доступа.
 * </p>
 */
@Entity
@Table(name = "users")
public class User {

    /** Уникальный идентификатор пользователя. */
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    /** Уникальное имя пользователя. */
    @Column(unique=true, nullable=false)
    private String username;

    /** Зашифрованный пароль пользователя (BCrypt). */
    @Column(nullable=false)
    private String password; // BCrypt encoded

    /** Роли пользователя, определяющие его права доступа. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name="user_id"),
            inverseJoinColumns = @JoinColumn(name="role_id"))
    private Set<Role> roles = new HashSet<>();

    /** Конструктор по умолчанию. */
    public User() {

    }

    /** @return уникальный идентификатор пользователя */
    public Long getId() {
        return id;
    }

    /** Устанавливает уникальный идентификатор пользователя.
     * @param id идентификатор пользователя
     */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return имя пользователя */
    public String getUsername() {
        return username;
    }

    /** Устанавливает имя пользователя.
     * @param username имя пользователя
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /** @return зашифрованный пароль пользователя */
    public String getPassword() {
        return password;
    }

    /** Устанавливает зашифрованный пароль пользователя.
     * @param password пароль (BCrypt)
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /** @return роли пользователя */
    public Set<Role> getRoles(){
        return roles;
    }

    /** Устанавливает роли пользователя.
     * @param roles набор ролей
     */
    public void setRoles(Set<Role> roles){
        this.roles = roles;
    }

}
