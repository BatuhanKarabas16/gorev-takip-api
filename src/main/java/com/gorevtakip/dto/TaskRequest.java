package com.gorevtakip.dto;

import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * İstemcinin görev eklerken (POST) ve güncellerken (PUT) gönderdiği veri.
 * id, createdAt gibi alanlar burada YOK: bunları istemci değil sunucu belirler.
 */
@Schema(description = "Görev eklerken veya güncellerken gönderilen bilgiler")
public record TaskRequest(

        @Schema(description = "Görevin başlığı. Zorunlu, en fazla 100 karakter.",
                example = "Rapor hazırla", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Başlık boş olamaz")
        @Size(max = 100, message = "Başlık en fazla 100 karakter olabilir")
        String title,

        @Schema(description = "Görevin ayrıntılı açıklaması. İsteğe bağlı, en fazla 500 karakter.",
                example = "Dönem sonu raporunu yazıp hocaya gönder")
        @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
        String description,

        @Schema(description = "Görevin durumu: TODO (yapılacak), IN_PROGRESS (devam ediyor), DONE (tamamlandı). "
                + "Boş bırakılırsa TODO olur.", example = "TODO")
        TaskStatus status,

        @Schema(description = "Görevin önceliği: LOW (düşük), MEDIUM (orta), HIGH (yüksek). "
                + "Boş bırakılırsa MEDIUM olur.", example = "HIGH")
        TaskPriority priority,

        @Schema(description = "Son teslim tarihi, yıl-ay-gün biçiminde. İsteğe bağlı.", example = "2026-12-15")
        LocalDate dueDate
) {
}
