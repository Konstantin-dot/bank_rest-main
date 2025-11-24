package com.example.bankcards.service;

import com.example.bankcards.entity.*;
import com.example.bankcards.dto.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Сервис для управления банковскими картами пользователей.
 * <p>
 * Содержит операции создания карт, изменение их статуса,
 * выполнение переводов между картами одного пользователя,
 * а также преобразование сущности карты в DTO.
 * </p>
 */
@Service
public class CardService {

    private final CardRepository cardRepo;
    private final UserRepository userRepo;
    private final CryptoService crypto;

    /**
     * Конструктор сервиса.
     *
     * @param cardRepo репозиторий банковских карт
     * @param userRepo репозиторий пользователей
     * @param crypto   сервис шифрования для хранения номеров карт
     */
    public CardService(CardRepository cardRepo, UserRepository userRepo, CryptoService crypto) {
        this.cardRepo = cardRepo;
        this.userRepo = userRepo;
        this.crypto = crypto;
    }

    /**
     * Создает новую банковскую карту для указанного пользователя.
     * Номер карты шифруется перед сохранением.
     *
     * @param dto      данные для создания карты
     * @param username имя пользователя, которому принадлежит карта
     * @return сохраненная сущность {@link Card}
     */
    public Card createCard(CardCreateDto dto, String username) {
        Card card = new Card();
        card.setCardNumberEnc(crypto.encrypt(dto.getCardNumber()));
        card.setOwnerName(dto.getOwnerName());
        card.setExpiry(dto.getExpiry());
        card.setBalance(dto.getBalance() == null ? BigDecimal.ZERO : dto.getBalance());
        card.setStatus(CardStatus.ACTIVE);
        userRepo.findByUsername(username).ifPresent(card::setUser);
        return cardRepo.save(card);
    }

    /**
     * Находит карту по ее идентификатору.
     *
     * @param id идентификатор карты
     * @return {@link Optional} с найденной картой или пустой объект
     */
    public Optional<Card> findById(Long id){
        return cardRepo.findById(id);
    }

    /**
     * Возвращает страницы карт, принадлежащих указанному пользователю,
     * с возможностью фильтрации по имени владельца карты.
     *
     * @param username    имя пользователя
     * @param ownerFilter фильтр по имени владельца (может быть null)
     * @param pageable    параметры пагинации
     * @return страница с картами пользователя
     */
    public Page<Card> findByUser(String username, String ownerFilter, Pageable pageable) {
        var user = userRepo.findByUsername(username).orElse(null);
        if (user == null) return Page.empty();
        if (ownerFilter == null || ownerFilter.isBlank()) {
            return cardRepo.findAllByUser(user, pageable);
        } else {
            return cardRepo.findAllByUserAndOwnerNameContainingIgnoreCase(user, ownerFilter, pageable);
        }
    }

    /**
     * Преобразует сущность {@link Card} в DTO {@link CardResponseDto},
     * расшифровывая номер карты и маскируя его.
     *
     * @param card сущность карты
     * @return DTO с публичной информацией о карте
     */
    public CardResponseDto toDto(Card card) {
        CardResponseDto r = new CardResponseDto();
        r.setId(card.getId());
        r.setMaskedNumber(crypto.maskNumber(crypto.decrypt(card.getCardNumberEnc())));
        r.setOwnerName(card.getOwnerName());
        r.setExpiry(card.getExpiry());
        r.setStatus(card.getStatus());
        r.setBalance(card.getBalance());
        return r;
    }

    /**
     * Блокирует карту, меняя ее статус на {@link CardStatus#BLOCKED}.
     *
     * @param card карта, которую нужно заблокировать
     * @return сохраненная обновленная карта
     */
    public Card blockCard(Card card) {
        card.setStatus(CardStatus.BLOCKED);
        return cardRepo.save(card);
    }

    /**
     * Активирует карту, устанавливая статус {@link CardStatus#ACTIVE}.
     *
     * @param card карта, которую нужно активировать
     * @return сохраненная обновленная карта
     */
    public Card activateCard(Card card) {
        card.setStatus(CardStatus.ACTIVE);
        return cardRepo.save(card);
    }

    /**
     * Удаляет карту из системы.
     *
     * @param card карта для удаления
     */
    public void deleteCard(Card card) {
        cardRepo.delete(card);
    }

    /**
     * Переводит средства между двумя картами одного и того же пользователя.
     * <p>
     * Операция выполняется в транзакции. Проверяется:
     * </p>
     * <ul>
     *     <li>оба идентификатора карт существуют;</li>
     *     <li>обе карты принадлежат указанному пользователю;</li>
     *     <li>обе карты находятся в статусе ACTIVE;</li>
     *     <li>на исходной карте достаточно средств.</li>
     * </ul>
     *
     * @param fromId   id карты, с которой списываются средства
     * @param toId     id карты, на которую поступают средства
     * @param amount   сумма перевода (должна быть положительной)
     * @param username имя пользователя, выполняющего операцию
     *
     * @throws IllegalArgumentException если сумма неверна или карта не найдена
     * @throws SecurityException если карты не принадлежат пользователю
     * @throws IllegalStateException если статус карты некорректен или недостаточно средств
     */
    @Transactional
    public void transferBetweenOwnCards(Long fromId, Long toId, BigDecimal amount, String username) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Card from = cardRepo.findById(fromId).orElseThrow(() -> new IllegalArgumentException("From card not found"));
        Card to = cardRepo.findById(toId).orElseThrow(() -> new IllegalArgumentException("To card not found"));

        if (from.getUser() == null || to.getUser() == null
                || !from.getUser().getUsername().equals(username)
                || !to.getUser().getUsername().equals(username)) {
            throw new SecurityException("Both cards must belong to the authenticated user");
        }

        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Both cards must be ACTIVE");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        cardRepo.save(from);
        cardRepo.save(to);
    }
}
