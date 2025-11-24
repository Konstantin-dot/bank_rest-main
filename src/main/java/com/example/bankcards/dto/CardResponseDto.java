package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO, представляющий информацию о банковской карте,
 * возвращаемую клиенту в API-ответе.
 * <p>
 * Содержит только безопасные для выдачи внешнему клиенту данные:
 * маскированный номер карты, имя владельца, срок действия,
 * статус и текущий баланс.
 * </p>
 */
public class CardResponseDto {

    /** Уникальный идентификатор карты. */
    private Long id;

    /** Маскированный номер карты (например, **** **** **** 1234). */
    private String maskedNumber;

    /** Имя владельца карты. */
    private String ownerName;

    /** Срок действия карты. */
    private LocalDate expiry;

    /** Статус карты (ACTIVE, BLOCKED, EXPIRED). */
    private CardStatus status;

    /** Текущий баланс карты. */
    private BigDecimal balance;

    /** @return идентификатор карты */
    public Long getId(){
        return id;
    }

    /**
     * Устанавливает идентификатор карты.
     * @param id идентификатор
     */
    public void setId(Long id){
        this.id = id;
    }

    /** @return маскированный номер карты */
    public String getMaskedNumber(){
        return maskedNumber;
    }

    /**
     * Устанавливает маскированный номер карты.
     * @param maskedNumber маскированный номер
     */
    public void setMaskedNumber(String maskedNumber){
        this.maskedNumber = maskedNumber;
    }

    /** @return имя владельца карты */
    public String getOwnerName(){
        return ownerName;
    }

    /**
     * Устанавливает имя владельца карты.
     * @param ownerName имя владельца
     */
    public void setOwnerName(String ownerName){
        this.ownerName = ownerName;
    }

    /** @return срок действия карты */
    public LocalDate getExpiry(){
        return expiry;
    }

    /**
     * Устанавливает срок действия карты.
     * @param expiry срок действия
     */
    public void setExpiry(LocalDate expiry){
        this.expiry = expiry;
    }

    /** @return статус карты */
    public CardStatus getStatus(){
        return status;
    }

    /**
     * Устанавливает статус карты.
     * @param status статус карты
     */
    public void setStatus(CardStatus status){
        this.status = status;
    }

    /** @return текущий баланс карты */
    public BigDecimal getBalance(){
        return balance;
    }

    /**
     * Устанавливает текущий баланс карты.
     * @param balance баланс
     */
    public void setBalance(BigDecimal balance){
        this.balance = balance;
    }
}
