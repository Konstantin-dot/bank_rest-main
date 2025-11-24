package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserDetailsServiceImpl;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * REST-контроллер для управления банковскими картами пользователя.
 * <p>
 * Позволяет создавать карты, просматривать их, получать баланс, совершать переводы между своими картами
 * и отправлять запрос на блокировку карты.
 */
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    /**
     * Конструктор контроллера.
     *
     * @param cardService сервис для работы с картами
     */
    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * Создаёт новую карту для аутентифицированного пользователя.
     *
     * @param dto данные карты для создания
     * @param ud данные аутентифицированного пользователя
     * @return DTO созданной карты
     */
    @PostMapping
    public ResponseEntity<?> createCard(@RequestBody CardCreateDto dto, @AuthenticationPrincipal UserDetails ud){
        Card c = cardService.createCard(dto, ud.getUsername());
        return ResponseEntity.ok(cardService.toDto(c));
    }

    /**
     * Получает список всех карт текущего пользователя с пагинацией и опциональным фильтром по владельцу.
     *
     * @param page номер страницы (по умолчанию 0)
     * @param size размер страницы (по умолчанию 10)
     * @param ownerFilter фильтр по имени владельца карты (необязательный)
     * @param ud данные аутентифицированного пользователя
     * @return страница DTO карт пользователя
     */
    @GetMapping
    public ResponseEntity<?> listMyCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String ownerFilter,
            @AuthenticationPrincipal UserDetails ud) {

        Pageable p = PageRequest.of(page, size);
        var cards = cardService.findByUser(ud.getUsername(), ownerFilter, p);
        var dtoPage = cards.map(cardService::toDto);
        return ResponseEntity.ok(dtoPage);
    }

    /**
     * Переводит средства между двумя картами текущего пользователя.
     *
     * @param dto данные перевода (ID карт и сумма)
     * @param ud данные аутентифицированного пользователя
     * @return статус выполнения операции
     */
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequestDto dto, @AuthenticationPrincipal UserDetails ud){
        try {
            cardService.transferBetweenOwnCards(dto.getFromCardId(), dto.getToCardId(), dto.getAmount(), ud.getUsername());
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Получает детальную информацию о конкретной карте пользователя.
     *
     * @param id ID карты
     * @param ud данные аутентифицированного пользователя
     * @return DTO карты или ошибка 403/404
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCard(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Card c = opt.get();
        if (c.getUser() == null || !c.getUser().getUsername().equals(ud.getUsername())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(cardService.toDto(c));
    }

    /**
     * Получает баланс конкретной карты текущего пользователя.
     *
     * @param id ID карты
     * @param ud данные аутентифицированного пользователя
     * @return баланс карты или ошибка 403/404
     */
    @GetMapping("/{id}/balance")
    public ResponseEntity<?> getBalance(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Card c = opt.get();
        if (c.getUser() == null || !c.getUser().getUsername().equals(ud.getUsername())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        return ResponseEntity.ok(c.getBalance());
    }

    /**
     * Создаёт запрос на блокировку карты текущего пользователя.
     * <p>
     * В текущей реализации карта сразу блокируется. В реальном приложении можно создавать заявку на проверку.
     *
     * @param id ID карты
     * @param ud данные аутентифицированного пользователя
     * @return сообщение о блокировке или ошибка 403/404
     */
    @PostMapping("/{id}/block-request")
    public ResponseEntity<?> requestBlock(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Card c = opt.get();
        if (c.getUser() == null || !c.getUser().getUsername().equals(ud.getUsername())) {
            return ResponseEntity.status(403).body("Forbidden");
        }
        // Здесь просто ставим статус BLOCKED — в реале можно создать заявку на ревью
        cardService.blockCard(c);
        return ResponseEntity.ok("Request processed: card blocked");
    }
}
