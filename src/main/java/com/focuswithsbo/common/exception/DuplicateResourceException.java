package com.focuswithsbo.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * DuplicateResourceException — Tekrar Eden Kaynak Hatası
 *
 * Zaten var olan bir kaynağı (e-posta adresi, kullanıcı adı vb.) tekrar
 * oluşturmaya çalışıldığında fırlatılır.
 * Spring tarafından HTTP 409 Conflict yanıtına dönüştürülür.
 *
 * Kullanım örneği:
 * {@code throw new DuplicateResourceException("Bu e-posta adresi zaten kayıtlı");}
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
