package com.focuswithsbo.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ApiResponse — Standart API Yanıt Sarmalayıcı (Wrapper)
 *
 * Tüm API endpoint'lerinden dönen yanıtlar bu sarmalayıcı içinde döner.
 * Bu sayede frontend tarafında tutarlı bir yanıt formatı garanti edilir.
 *
 * Doğrudan veri döndürmek yerine her zaman bu format kullanılmasının avantajları:
 * 1. Frontend, her yanıtın aynı yapıda olacağını bilir (öngörülebilirlik)
 * 2. Hata durumlarında da aynı format kullanılır (tutarlılık)
 * 3. İleride ek meta veriler (sayfalama, zaman damgası vb.) kolayca eklenebilir
 *
 * Kullanım örnekleri:
 *   Başarılı: { "success": true,  "message": "Kayıt başarılı", "data": { ... } }
 *   Hatalı:   { "success": false, "message": "Email zaten kayıtlı", "data": null }
 *
 * @param <T> yanıtta taşınacak veri tipi (User, Token, List, vb.)
 *
 * {@code @JsonInclude(NON_NULL)}: data alanı null ise JSON çıktısında gösterilmez.
 * Bu, hata yanıtlarında gereksiz "data: null" alanını engeller.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** İşlemin başarılı olup olmadığını belirten bayrak */
    private boolean success;

    /** Kullanıcıya gösterilebilecek açıklayıcı mesaj */
    private String message;

    /** Yanıtta taşınan veri (başarılı işlemlerde dolu, hata durumlarında null) */
    private T data;

    /**
     * Başarılı yanıt oluşturmak için yardımcı fabrika metodu.
     *
     * @param message başarı mesajı
     * @param data döndürülecek veri
     * @return başarılı ApiResponse nesnesi
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Hatalı yanıt oluşturmak için yardımcı fabrika metodu.
     *
     * @param message hata mesajı
     * @return hatalı ApiResponse nesnesi (data = null)
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
