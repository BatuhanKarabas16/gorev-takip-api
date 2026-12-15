# Görev Takip API

Spring Boot ile geliştirilmiş, arayüzsüz (sadece backend) basit bir görev takip sistemi.
Görevler REST uç noktaları üzerinden eklenir, listelenir, güncellenir ve silinir; veriler veritabanında saklanır.

## Kullanılan teknolojiler

| Teknoloji | Ne için |
|---|---|
| Java 21 | Programlama dili |
| Spring Boot 3.5 | Uygulama çatısı (gömülü Tomcat sunucusu dahil) |
| Spring Data JPA + Hibernate | Veritabanı erişimi, SQL yazmadan |
| H2 Database | Varsayılan veritabanı (kurulum gerektirmez, dosyaya kaydeder) |
| MySQL (isteğe bağlı) | `mysql` profili ile gerçek sunucu veritabanı |
| Bean Validation | Gelen verinin doğrulanması |
| springdoc-openapi (Swagger) | API dokümantasyonu ve tarayıcıdan deneme |
| JUnit 5, Mockito, MockMvc | Birim ve entegrasyon testleri |
| Maven (Wrapper) | Derleme ve bağımlılık yönetimi |

## Çalıştırma

Gereken: **Java 21** (`java -version` ile kontrol edin). Maven kurmanız gerekmez, proje içindeki `mvnw` onu kendisi indirir.

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux: `./mvnw spring-boot:run`

Uygulama açılınca:

- API: <http://localhost:8080/api/tasks>
- Swagger arayüzü: <http://localhost:8080/swagger-ui.html>
- H2 veritabanı konsolu: <http://localhost:8080/h2-console>
  (JDBC URL: `jdbc:h2:file:./data/gorevdb`, kullanıcı: `sa`, şifre boş)

İlk açılışta veritabanı boşsa 4 örnek görev eklenir.

### Testleri çalıştırma

```powershell
.\mvnw.cmd test
```

### MySQL ile çalıştırma (isteğe bağlı)

```sql
CREATE DATABASE gorevdb;
```

```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="sifreniz"; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

## Uç noktalar

| Metot | Yol | Açıklama | Başarılı cevap |
|---|---|---|---|
| GET | `/api/tasks` | Tüm görevleri listeler | 200 |
| GET | `/api/tasks?status=TODO&priority=HIGH` | Duruma/önceliğe göre filtreler | 200 |
| GET | `/api/tasks/{id}` | Tek görevi getirir | 200 (yoksa 404) |
| POST | `/api/tasks` | Yeni görev ekler | 201 + `Location` başlığı |
| PUT | `/api/tasks/{id}` | Görevin tüm alanlarını günceller | 200 (yoksa 404) |
| PATCH | `/api/tasks/{id}/status` | Sadece durumu değiştirir | 200 (yoksa 404) |
| DELETE | `/api/tasks/{id}` | Görevi siler | 204 (yoksa 404) |

**Durum (`status`):** `TODO`, `IN_PROGRESS`, `DONE`
**Öncelik (`priority`):** `LOW`, `MEDIUM`, `HIGH`

### Örnek istek

```http
POST /api/tasks
Content-Type: application/json

{
  "title": "Rapor hazırla",
  "description": "Dönem sonu raporu",
  "priority": "HIGH",
  "dueDate": "2026-12-15"
}
```

Cevap (`201 Created`):

```json
{
  "id": 5,
  "title": "Rapor hazırla",
  "description": "Dönem sonu raporu",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2026-12-15",
  "createdAt": "2026-11-29T20:14:15.18",
  "updatedAt": "2026-11-29T20:14:15.18"
}
```

### Hata cevabı örneği

```json
{
  "timestamp": "2026-11-29T20:15:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Gönderilen veri geçersiz",
  "path": "/api/tasks",
  "fieldErrors": { "title": "Başlık boş olamaz" }
}
```

Tüm örnek istekler [`api-istekleri.http`](api-istekleri.http) dosyasında. IntelliJ IDEA veya VS Code (REST Client eklentisi) ile tek tıkla gönderilebilir.

## Proje yapısı

```
src/main/java/com/gorevtakip
├── GorevTakipApplication.java   Giriş noktası
├── controller/TaskController    HTTP isteklerini karşılar
├── service/TaskService          İş mantığı
├── repository/TaskRepository    Veritabanı erişimi
├── entity/                      Task tablosu ve enum'lar
├── dto/                         İstek / cevap nesneleri
├── exception/                   Hata yönetimi (404, 400)
└── config/                      Swagger ayarı, örnek veri
```

Ayrıntılı açıklama: [docs/ACIKLAMA.md](docs/ACIKLAMA.md)
Git iş akışı ve görev dağılımı: [docs/GIT-REHBERI.md](docs/GIT-REHBERI.md)

## Ekip

| Üye | GitHub | Sorumluluk |
|---|---|---|
| Batuhan Karabaş | [@BatuhanKarabas16](https://github.com/BatuhanKarabas16) | Veri katmanı: entity, repository, veritabanı ayarları, hata yönetimi, entegrasyon testleri |
| Ataberk Ergin | [@ataberkergin](https://github.com/ataberkergin) | API katmanı: service, controller, DTO, doğrulama, Swagger, birim testleri |
| Birlikte | | README, kod incelemeleri (pull request) |
