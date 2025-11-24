package com.example.bankcards.service;

import com.example.bankcards.entity.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.*;

class CardServiceTest {

    @Mock CardRepository cardRepo;
    @Mock UserRepository userRepo;
    CryptoService crypto = new CryptoService("0123456789ABCDEF");
    CardService service;

    @BeforeEach
    void init(){
        MockitoAnnotations.openMocks(this);
        service = new CardService(cardRepo, userRepo, crypto);
    }

    @Test
    void transferBetweenOwnCards_success() {
        User u = new User();
        u.setUsername("user1");

        Card from = new Card();
        from.setId(1L);
        from.setUser(u);
        from.setBalance(new BigDecimal("100.00"));
        from.setStatus(CardStatus.ACTIVE);

        Card to = new Card();
        to.setId(2L);
        to.setUser(u);
        to.setBalance(new BigDecimal("10.00"));
        to.setStatus(CardStatus.ACTIVE);

        when(cardRepo.findById(1L)).thenReturn(Optional.of(from));
        when(cardRepo.findById(2L)).thenReturn(Optional.of(to));
        when(cardRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        service.transferBetweenOwnCards(1L, 2L, new BigDecimal("20.00"), "user1");

        Assertions.assertEquals(new BigDecimal("80.00"), from.getBalance());
        Assertions.assertEquals(new BigDecimal("30.00"), to.getBalance());
    }
}
