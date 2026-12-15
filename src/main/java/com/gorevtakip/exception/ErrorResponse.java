package com.gorevtakip.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tüm hatalarda istemciye dönen standart gövde.
 * fieldErrors sadece doğrulama hatalarında doludur; boşsa JSON'a hiç yazılmaz.
 *
 * Alanlara tek tek örnek yazmak yerine aşağıda her hata türü için ayrı örnek var.
 * Controller'daki @ApiResponse'lar bu örnekleri kullanır; böylece Swagger'da
 * 404 cevabında fieldErrors, 400 cevabında da 404 yazmaz.
 */
@Schema(description = "Hata durumunda dönen bilgiler")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        @Schema(description = "Hatanın oluştuğu zaman")
        LocalDateTime timestamp,

        @Schema(description = "HTTP durum kodu (400 veya 404)")
        int status,

        @Schema(description = "Durum kodunun kısa adı (Bad Request veya Not Found)")
        String error,

        @Schema(description = "Hatanın Türkçe açıklaması")
        String message,

        @Schema(description = "İsteğin gönderildiği adres")
        String path,

        @Schema(description = "Sadece doğrulama hatalarında: hangi alan neden hatalı")
        Map<String, String> fieldErrors
) {

    /** 404: istenen numarada görev yok */
    public static final String ORNEK_404 = """
            {
              "timestamp": "2026-11-29T20:15:00",
              "status": 404,
              "error": "Not Found",
              "message": "Görev bulunamadı: id=99",
              "path": "/api/tasks/99"
            }""";

    /** 400: gönderilen gövde doğrulamadan geçmedi (ör. başlık boş) */
    public static final String ORNEK_400_DOGRULAMA = """
            {
              "timestamp": "2026-11-29T20:15:00",
              "status": 400,
              "error": "Bad Request",
              "message": "Gönderilen veri geçersiz",
              "path": "/api/tasks",
              "fieldErrors": {
                "title": "Başlık boş olamaz"
              }
            }""";

    /** 400: PATCH'te durum boş gönderildi */
    public static final String ORNEK_400_DURUM = """
            {
              "timestamp": "2026-11-29T20:15:00",
              "status": 400,
              "error": "Bad Request",
              "message": "Gönderilen veri geçersiz",
              "path": "/api/tasks/1/status",
              "fieldErrors": {
                "status": "Durum boş olamaz"
              }
            }""";

    /** 400: listelemede geçersiz filtre değeri (?status=BITTI) */
    public static final String ORNEK_400_PARAMETRE = """
            {
              "timestamp": "2026-11-29T20:15:00",
              "status": 400,
              "error": "Bad Request",
              "message": "'status' parametresi için geçersiz değer: BITTI",
              "path": "/api/tasks"
            }""";
}
