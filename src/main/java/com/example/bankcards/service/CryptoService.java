package com.example.bankcards.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
/**
 * Сервис для шифрования и расшифровки данных,
 * а также маскирования номеров банковских карт.
 * <p>
 * Использует симметричный алгоритм AES (режим ECB, PKCS5 padding).
 * Ключ шифрования передается через параметр окружения
 * {@code security.crypto.key} и должен иметь длину 16 байт.
 * </p>
 */
@Service
public class CryptoService {

    private final SecretKeySpec secretKey;

    /**
     * Создает сервис шифрования с указанным AES-ключом.
     *
     * @param key симметричный ключ длиной 16 байт (AES-128),
     *            получаемый из файла конфигурации или переменной окружения
     */
    public CryptoService(@Value("${security.crypto.key}") String key) {
        // key должен быть 16 байт (AES-128).
        this.secretKey = new SecretKeySpec(key.getBytes(), "AES");
    }

    /**
     * Шифрует строку с использованием AES.
     *
     * @param plain обычный текст (например, номер карты)
     * @return Base64-представление зашифрованных данных
     *
     * @throws RuntimeException если возникает ошибка шифрования
     */
    public String encrypt(String plain) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] enc = cipher.doFinal(plain.getBytes());
            return Base64.getEncoder().encodeToString(enc);
        } catch (Exception e) {
            throw new RuntimeException("Encryption error", e);
        }
    }

    /**
     * Расшифровывает Base64-зашифрованные данные.
     *
     * @param encrypted строка, зашифрованная методом {@link #encrypt(String)}
     * @return исходная строка
     *
     * @throws RuntimeException если возникает ошибка расшифровки
     */
    public String decrypt(String encrypted) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            throw new RuntimeException("Decryption error", e);
        }
    }

    /**
     * Маскирует номер карты, скрывая все цифры, кроме последних четырёх.
     * <p>
     * Пример: {@code "1234 5678 9999 0000"} → {@code "**** **** **** 0000"}.
     * </p>
     *
     * @param plainNumber открытый номер карты (с пробелами или без)
     * @return маскированный номер или {@code "****"}, если номер слишком короткий
     */
    public String maskNumber(String plainNumber) {
        if (plainNumber == null) return null;
        String digitsOnly = plainNumber.replaceAll("\\D", "");
        if (digitsOnly.length() < 4) return "****";
        String last4 = digitsOnly.substring(digitsOnly.length() - 4);
        return "**** **** **** " + last4;
    }
}
