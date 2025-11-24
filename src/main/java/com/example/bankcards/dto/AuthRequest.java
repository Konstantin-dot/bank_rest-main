package com.example.bankcards.dto;

/**
 * DTO для запроса аутентификации.
 * <p>
 * Содержит имя пользователя и пароль,
 * которые используются для выполнения входа в систему.
 * </p>
 */
public class AuthRequest {

    /** Имя пользователя для входа. */
    private String username;

    /** Пароль пользователя. */
    private String password;

    /** @return имя пользователя */
    public String getUsername(){
        return username;
    }

    /**
     * Устанавливает имя пользователя.
     * @param username имя пользователя
     */
    public void setUsername(String username){
        this.username = username;
    }

    /** @return пароль пользователя */
    public String getPassword(){
        return password;
    }

    /**
     * Устанавливает пароль пользователя.
     * @param password пароль
     */
    public void setPassword(String password){
        this.password = password;
    }

}
