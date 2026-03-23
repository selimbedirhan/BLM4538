# Focus With SBÖ

📂 **Google Drive Klasörü:** [https://drive.google.com/drive/folders/1r0F2w2ImQOoyuH9ToxLYBQGdyheTfkpb](https://drive.google.com/drive/folders/1r0F2w2ImQOoyuH9ToxLYBQGdyheTfkpb)

---

## 👤 Kişisel Bilgiler

| | |
|---|---|
| **Ad Soyad** | Selim Bedirhan Öztürk |
| **Öğrenci No** | 20291277 |

---

## 💡 Projenin Genel Fikri

**Focus With SBÖ**, öğrencilerinin ders çalışma süreçlerini daha verimli hale getirmek için tasarlanmış bir akademik odaklanma ve verimlilik platformudur. Kullanıcılar odaklanma oturumları başlatabilir, arkadaşlarıyla çalışma odaları oluşturabilir, mesajlaşabilir ve günlük istatistiklerini takip edebilir. Proje, öğrencilerin birlikte çalışma motivasyonunu artırmayı hedeflemektedir.

---

## 🛠 Kullanılan Teknolojiler

- **Backend:** Java 17, Spring Boot 3.2.5
- **Veritabanı:** PostgreSQL 16
- **Önbellek:** Redis 7
- **Kimlik Doğrulama:** JWT (JSON Web Token)
- **Migration:** Flyway
- **Containerization:** Docker & Docker Compose
- **Diğer:** Lombok, Spring Security, Spring Data JPA

## 📁 Proje Yapısı

```
src/main/java/com/focuswithsbo/
├── auth/          # Kimlik doğrulama (register, login, JWT)
├── user/          # Kullanıcı yönetimi
├── focussession/  # Odaklanma oturumları
├── room/          # Çalışma odaları
├── friendship/    # Arkadaşlık sistemi
├── message/       # Mesajlaşma
├── dailystats/    # Günlük istatistikler
└── common/        # Ortak yapılar (config, exception, dto)
```

## 🚀 Kurulum

```bash
# 1. Repoyu klonlayın
git clone https://github.com/selimbedirhan/BLM4538.git

# 2. Docker ile veritabanlarını başlatın
docker-compose up -d

# 3. Uygulamayı çalıştırın
./mvnw spring-boot:run
```

Uygulama `http://localhost:8080` adresinde çalışacaktır.
