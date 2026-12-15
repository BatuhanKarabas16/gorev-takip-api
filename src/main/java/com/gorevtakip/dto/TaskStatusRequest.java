package com.gorevtakip.dto;

import com.gorevtakip.entity.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Sadece durumu değiştirmek için (PATCH) gönderilen veri. */
@Schema(description = "Görevin yeni durumu")
public record TaskStatusRequest(

        @Schema(description = "Yeni durum: TODO (yapılacak), IN_PROGRESS (devam ediyor), DONE (tamamlandı). Zorunlu.",
                example = "DONE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Durum boş olamaz")
        TaskStatus status
) {
}
