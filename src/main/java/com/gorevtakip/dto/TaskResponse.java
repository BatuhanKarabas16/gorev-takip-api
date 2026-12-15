package com.gorevtakip.dto;

import com.gorevtakip.entity.Task;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Sunucunun istemciye döndürdüğü görev verisi.
 * Entity'yi doğrudan döndürmek yerine bunu kullanırız; böylece veritabanı
 * yapısı değişse bile API'nin dışarıya verdiği şekil sabit kalır.
 */
@Schema(description = "Sunucunun döndürdüğü görev bilgileri")
public record TaskResponse(
        @Schema(description = "Görevin numarası (veritabanı otomatik verir)", example = "1")
        Long id,

        @Schema(description = "Görevin başlığı", example = "Rapor hazırla")
        String title,

        @Schema(description = "Görevin açıklaması (boş olabilir)", example = "Dönem sonu raporunu yazıp hocaya gönder")
        String description,

        @Schema(description = "Durum: TODO (yapılacak), IN_PROGRESS (devam ediyor), DONE (tamamlandı)", example = "TODO")
        TaskStatus status,

        @Schema(description = "Öncelik: LOW (düşük), MEDIUM (orta), HIGH (yüksek)", example = "HIGH")
        TaskPriority priority,

        @Schema(description = "Son teslim tarihi (boş olabilir)", example = "2026-12-15")
        LocalDate dueDate,

        @Schema(description = "Görevin eklendiği zaman (otomatik)", example = "2026-11-29T20:14:15")
        LocalDateTime createdAt,

        @Schema(description = "Görevin son güncellendiği zaman (otomatik)", example = "2026-11-29T20:14:15")
        LocalDateTime updatedAt
) {
    /** Entity'den DTO'ya dönüştürür. */
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
