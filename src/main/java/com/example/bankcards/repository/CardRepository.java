package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для работы с сущностями {@link Card}.
 * <p>
 * Содержит методы поиска карт по пользователю и дополнительным критериям.
 * Поддерживает пагинацию через {@link Pageable}.
 * </p>
 */
public interface CardRepository extends JpaRepository<Card, Long> {

    /**
     * Возвращает страницу карт, принадлежащих указанному пользователю.
     *
     * @param user пользователь, чьи карты необходимо получить
     * @param pageable параметры пагинации
     * @return страница карт пользователя
     */
    Page<Card> findAllByUser(User user, Pageable pageable);

    /**
     * Возвращает страницу карт пользователя,
     * у которых имя владельца содержит указанную строку (без учёта регистра).
     *
     * @param user пользователь, чьи карты фильтруются
     * @param ownerName часть имени владельца (поиск по подстроке)
     * @param pageable параметры пагинации
     * @return страница отфильтрованных карт
     */
    Page<Card> findAllByUserAndOwnerNameContainingIgnoreCase(
            User user,
            String ownerName,
            Pageable pageable
    );
}
