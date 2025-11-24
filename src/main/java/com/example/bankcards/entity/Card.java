package com.example.bankcards.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Сущность, представляющая банковскую карту.
 * <p>
 * Карта содержит зашифрованный номер, имя владельца, срок действия, статус и баланс.
 * Может быть связана с пользователем {@link User}.
 * </p>
 */
@Entity
@Table(name = "cards")
public class Card {

    /** Уникальный идентификатор карты. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // база сама назначает значение id при вставке записи
    private Long id;

    /** Зашифрованный номер карты. */
    @Column(name = "card_number_enc", nullable = false, length = 1024)
    private String cardNumberEnc;

    /** Имя владельца карты. */
    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    /** Срок действия карты. */
    @Column(name = "expiry", nullable = false)
    private LocalDate expiry;

    /** Статус карты (ACTIVE, BLOCKED и т.д.). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status = CardStatus.ACTIVE;

    /** Баланс карты. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    /** Связь с пользователем, которому принадлежит карта. Может быть null. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Конструктор по умолчанию. */
    public Card() {}



    /** @return уникальный идентификатор карты */
    public Long getId() {
        return id;
    }

    /** Устанавливает уникальный идентификатор карты.
     * @param id идентификатор карты
     */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return зашифрованный номер карты */
    public String getCardNumberEnc() {
        return cardNumberEnc;
    }

    /** Устанавливает зашифрованный номер карты.
     * @param cardNumberEnc зашифрованный номер
     */
    public void setCardNumberEnc(String cardNumberEnc) {
        this.cardNumberEnc = cardNumberEnc;
    }

    /** @return имя владельца карты */
    public String getOwnerName() {
        return ownerName;
    }

    /** Устанавливает имя владельца карты.
     * @param ownerName имя владельца
     */
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /** @return срок действия карты */
    public LocalDate getExpiry() {
        return expiry;
    }

    /** Устанавливает срок действия карты.
     * @param expiry срок действия
     */
    public void setExpiry(LocalDate expiry) {
        this.expiry = expiry;
    }

    /** @return статус карты */
    public CardStatus getStatus() {
        return status;
    }

    /** Устанавливает статус карты.
     * @param status статус карты
     */
    public void setStatus(CardStatus status) {
        this.status = status;
    }

    /** @return баланс карты */
    public BigDecimal getBalance() {
        return balance;
    }

    /** Устанавливает баланс карты.
     * @param balance баланс карты
     */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    /** @return пользователь, которому принадлежит карта (может быть null) */
    public User getUser() {
        return user;
    }

    /** Устанавливает пользователя, которому принадлежит карта.
     * @param user пользователь карты
     */
    public void setUser(User user) {
        this.user = user;
    }

}
