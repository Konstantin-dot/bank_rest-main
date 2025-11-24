package com.example.bankcards.dto;

/**
 * DTO, представляющий ответ на запрос аутентификации.
 * <p>
 * Содержит выданный JWT-токен, который клиент использует
 * для последующих авторизованных запросов.
 * </p>
 */
public class AuthResponse {

    /** JWT-токен, выданный после успешной аутентификации. */
    private String token;

    /**
     * Создаёт новый объект ответа аутентификации.
     *
     * @param token выданный JWT-токен
     */
    public AuthResponse(String token){
        this.token = token;
    }

    /** @return JWT-токен */
    public String getToken(){
        return token;
    }

    /**
     * Устанавливает JWT-токен.
     *
     * @param token токен
     */
    public void setToken(String token){
        this.token = token;
    }
}
