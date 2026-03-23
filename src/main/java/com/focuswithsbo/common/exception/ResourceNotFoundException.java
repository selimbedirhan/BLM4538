package com.focuswithsbo.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ResourceNotFoundException — Kaynak Bulunamadı Hatası
 *
 * Veritabanında aranan bir kaynak (kullanıcı, oda, oturum vb.) bulunamadığında
 * fırlatılır. Spring tarafından HTTP 404 Not Found yanıtına dönüştürülür.
 *
 * Kullanım örneği:
 * {@code throw new ResourceNotFoundException("Kullanıcı", "id", userId);}
 * → "Kullanıcı bulunamadı: id = 550e8400-e29b-..."
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s bulunamadı: %s = %s", resourceName, fieldName, fieldValue));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
