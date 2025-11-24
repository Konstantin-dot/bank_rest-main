package com.example.bankcards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс запуска Spring Boot приложения "Bankcards".
 * <p>
 * Аннотация {@link SpringBootApplication} включает автоматическую конфигурацию Spring Boot,
 * сканирование компонентов и настройку приложения.
 * <p>
 * Содержит точку входа {@link #main(String[])} для запуска приложения.
 */
@SpringBootApplication
public class BankcardsApplication {

    /**
     * Точка входа в приложение Spring Boot.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(BankcardsApplication.class, args);
    }
}
