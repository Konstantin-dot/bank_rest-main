package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.CardService;
import com.example.bankcards.repository.CardRepository;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST-контроллер для администрирования карт.
 * <p>
 * Все методы доступны только пользователю с ролью администратора.
 * Предоставляет функционал просмотра, создания, блокировки, активации и удаления карт.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CardService cardService;

    /**
     * Конструктор контроллера.
     *
     * @param cardService сервис для работы с картами
     */
    public AdminController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * Получение списка всех карт с постраничной разбивкой.
     *
     * @param page номер страницы (по умолчанию 0)
     * @param size размер страницы (по умолчанию 20)
     * @return страница карт в виде DTO
     */
    @GetMapping("/cards")
    public ResponseEntity<?> listAll(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        Page<Card> p = cardService.findByUser("admin", null, PageRequest.of(page, size)); // пример
        // лучше: добавить метод cardService.findAll(Pageable)
        return ResponseEntity.ok(p.map(cardService::toDto));
    }

    /**
     * Создание новой карты администратором.
     * <p>
     * Карта привязывается к пользователю "admin".
     *
     * @param dto данные для создания карты
     * @return созданная карта в виде DTO
     */
    @PostMapping("/cards")
    public ResponseEntity<?> createCard(@RequestBody CardCreateDto dto){
        // admin creates card and not attached to any user
        Card c = cardService.createCard(dto, "admin");
        return ResponseEntity.ok(cardService.toDto(c));
    }

    /**
     * Блокировка карты по её ID.
     *
     * @param id идентификатор карты
     * @return заблокированная карта в виде DTO или 404, если карта не найдена
     */
    @PutMapping("/cards/{id}/block")
    public ResponseEntity<?> block(@PathVariable Long id){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(cardService.toDto(cardService.blockCard(opt.get())));
    }

    /**
     * Активация карты по её ID.
     *
     * @param id идентификатор карты
     * @return активированная карта в виде DTO или 404, если карта не найдена
     */
    @PutMapping("/cards/{id}/activate")
    public ResponseEntity<?> activate(@PathVariable Long id){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(cardService.toDto(cardService.activateCard(opt.get())));
    }

    /**
     * Удаление карты по её ID.
     *
     * @param id идентификатор карты
     * @return сообщение об успешном удалении или 404, если карта не найдена
     */
    @DeleteMapping("/cards/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        var opt = cardService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        cardService.deleteCard(opt.get());
        return ResponseEntity.ok("Deleted");
    }
}
