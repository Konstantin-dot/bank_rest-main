package com.example.bankcards.dto;

/**
 * DTO для создания новой банковской карты.
 * <p>
 * Содержит данные, передаваемые клиентом при создании карты.
 * Номер карты передаётся в открытом виде и будет зашифрован
 * сервисом перед сохранением.
 * </p>
 */
import java.math.BigDecimal;
import java.time.LocalDate;

public class CardCreateDto {

    /** Номер карты в открытом виде (будет зашифрован при обработке). */
    private String cardNumber; // plain number on input (will be encrypted)

    /** Имя владельца карты. */
    private String ownerName;

    /** Срок действия карты. */
    private LocalDate expiry;

    /** Начальный баланс карты. */
    private BigDecimal balance;

    /** @return номер карты (до шифрования) */
    public String getCardNumber(){
        return cardNumber;
    }

    /**
     * Устанавливает номер карты в открытом виде.
     * @param cardNumber номер карты
     */
    public void setCardNumber(String cardNumber){
        this.cardNumber = cardNumber;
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
     * @param expiry срок действия карты
     */
    public void setExpiry(LocalDate expiry){
        this.expiry = expiry;
    }

    /** @return начальный баланс карты */
    public BigDecimal getBalance(){
        return balance;
    }

    /**
     * Устанавливает начальный баланс карты.
     * @param balance баланс
     */
    public void setBalance(BigDecimal balance){
        this.balance = balance;
    }

}
