package com.focuswithsbo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Focus With SBÖ — Ana Uygulama Giriş Noktası
 *
 * Bu sınıf, Spring Boot uygulamasını başlatan ana sınıftır.
 * {@link SpringBootApplication} anotasyonu üç işlevi birleştirir:
 *
 * 1. {@code @Configuration}    — Bu sınıfın bir Spring konfigürasyon sınıfı olduğunu belirtir
 * 2. {@code @EnableAutoConfiguration} — Spring Boot'un classpath'teki bağımlılıklara göre
 *                                       otomatik yapılandırma yapmasını sağlar
 * 3. {@code @ComponentScan}    — Bu paketin altındaki tüm bileşenleri (Controller, Service,
 *                                Repository vb.) otomatik olarak tarar ve Spring konteynerine
 *                                kaydeder
 */
@SpringBootApplication
public class FocusWithSboApplication {

    /**
     * Uygulamanın başlatıldığı main metodu.
     *
     * {@code SpringApplication.run()} çağrısı şu işlemleri gerçekleştirir:
     * - Gömülü Tomcat sunucusunu başlatır (varsayılan port: 8080)
     * - Spring IoC (Inversion of Control) konteynerini oluşturur
     * - Tüm bean'leri tarar, oluşturur ve bağımlılıklarını enjekte eder
     * - Flyway migration'larını çalıştırır (veritabanı şemasını günceller)
     * - Uygulama hazır olduğunda "Started FocusWithSboApplication" mesajını yazdırır
     *
     * @param args komut satırı argümanları (örn: --server.port=9090)
     */
    public static void main(String[] args) {
        SpringApplication.run(FocusWithSboApplication.class, args);
    }
}
