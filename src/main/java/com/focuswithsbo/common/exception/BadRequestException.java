package com.focuswithsbo.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * BadRequestException — Geçersiz İstek Hatası
 *
 * İstemciden gelen istek geçersiz veya eksik olduğunda fırlatılır.
 * Spring tarafından HTTP 400 Bad Request yanıtına dönüştürülür.
 *
 * Kullanım örneği:
 * {@code throw new BadRequestException("Şifre en az 8 karakter olmalıdır");}
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
