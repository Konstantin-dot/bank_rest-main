package com.example.bankcards.dto;

import java.math.BigDecimal;

/**
 * DTO для запроса перевода средств между двумя картами.
 * <p>
 * Содержит идентификаторы карты отправителя, карты получателя
 * и сумму перевода.
 * </p>
 */
public class TransferRequestDto {

    /** Идентификатор карты, с которой списываются средства. */
    private Long fromCardId;

    /** Идентификатор карты, на которую зачисляются средства. */
    private Long toCardId;

    /** Сумма перевода. */
    private BigDecimal amount;

    /** @return идентификатор карты-отправителя */
    public Long getFromCardId(){
        return fromCardId;
    }

    /**
     * Устанавливает идентификатор карты-отправителя.
     * @param fromCardId ID карты списания
     */
    public void setFromCardId(Long fromCardId){
        this.fromCardId = fromCardId;
    }

    /** @return идентификатор карты-получателя */
    public Long getToCardId(){
        return toCardId;
    }

    /**
     * Устанавливает идентификатор карты-получателя.
     * @param toCardId ID карты зачисления
     */
    public void setToCardId(Long toCardId){
        this.toCardId = toCardId;
    }

    /** @return сумма перевода */
    public BigDecimal getAmount(){
        return amount;
    }

    /**
     * Устанавливает сумму перевода.
     * @param amount сумма перевода
     */
    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }

}
