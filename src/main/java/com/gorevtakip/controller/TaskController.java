package com.gorevtakip.controller;

import com.gorevtakip.dto.TaskRequest;
import com.gorevtakip.dto.TaskResponse;
import com.gorevtakip.dto.TaskStatusRequest;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import com.gorevtakip.exception.ErrorResponse;
import com.gorevtakip.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP katmanı: gelen isteği karşılar, Service'e iletir, sonucu
 * doğru HTTP durum koduyla döndürür. Burada iş mantığı yoktur.
 *
 * @Operation, @Parameter ve @ApiResponse anotasyonları sadece Swagger
 * sayfasındaki açıklamalar içindir; uygulamanın çalışmasını etkilemez.
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Görevler", description = "Görev ekleme, listeleme, güncelleme ve silme işlemleri")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Görevleri listele",
            description = "Tüm görevleri en yeniden eskiye doğru getirir. Durum ve öncelik kutularını boş bırakırsan "
                    + "filtre uygulanmaz; seçersen sadece o değere sahip görevler gelir.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Görev listesi döndü (hiç görev yoksa boş liste: [])"),
            @ApiResponse(responseCode = "400", description = "Durum veya öncelik için geçersiz bir değer gönderildi",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_400_PARAMETRE)))
    })
    public List<TaskResponse> getAll(
            @Parameter(description = "İsteğe bağlı. Sadece bu durumdaki görevleri getirir: TODO (yapılacak), "
                    + "IN_PROGRESS (devam ediyor), DONE (tamamlandı)")
            @RequestParam(required = false) TaskStatus status,
            @Parameter(description = "İsteğe bağlı. Sadece bu öncelikteki görevleri getirir: LOW (düşük), "
                    + "MEDIUM (orta), HIGH (yüksek)")
            @RequestParam(required = false) TaskPriority priority) {
        return taskService.getAll(status, priority); // 200 OK
    }

    @GetMapping("/{id}")
    @Operation(summary = "Tek görevi getir", description = "Numarası (id) verilen görevin tüm bilgilerini döndürür.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Görev bulundu"),
            @ApiResponse(responseCode = "404", description = "Bu numarada bir görev yok",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_404)))
    })
    public TaskResponse getById(
            @Parameter(description = "Görevin numarası. Listeleme sonucundaki \"id\" alanına bakabilirsin.", example = "1")
            @PathVariable Long id) {
        return taskService.getById(id); // 200 OK ya da 404
    }

    @PostMapping
    @Operation(summary = "Yeni görev ekle",
            description = "Sadece \"title\" (başlık) zorunludur. Durum gönderilmezse TODO, öncelik gönderilmezse "
                    + "MEDIUM olur. id ve tarih bilgileri sunucu tarafından otomatik verilir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Görev eklendi. Cevabın \"Location\" başlığında yeni görevin adresi var."),
            @ApiResponse(responseCode = "400", description = "Gönderilen veri hatalı (ör. başlık boş). "
                    + "\"fieldErrors\" alanı hangi bilginin neden hatalı olduğunu söyler.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_400_DOGRULAMA)))
    })
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        TaskResponse created = taskService.create(request);
        // 201 Created + Location başlığı: yeni kaydın adresi (/api/tasks/5 gibi)
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Görevi tamamen güncelle",
            description = "Görevin TÜM bilgilerini gönderdiğin değerlerle değiştirir. Göndermediğin alanlar "
                    + "silinir (açıklama, son tarih) ya da varsayılan değere döner (durum, öncelik). "
                    + "Sadece durumu değiştirmek istiyorsan PATCH işlemini kullan.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Görev güncellendi"),
            @ApiResponse(responseCode = "400", description = "Gönderilen veri hatalı",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_400_DOGRULAMA))),
            @ApiResponse(responseCode = "404", description = "Bu numarada bir görev yok",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_404)))
    })
    public TaskResponse update(
            @Parameter(description = "Güncellenecek görevin numarası", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request); // 200 OK ya da 404
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Sadece görevin durumunu değiştir",
            description = "Görevin diğer bilgilerine dokunmadan sadece durumunu değiştirir. "
                    + "Örneğin bir görevi tamamlandı olarak işaretlemek için \"status\": \"DONE\" gönder.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Durum değişti"),
            @ApiResponse(responseCode = "400", description = "Durum boş ya da geçersiz (TODO, IN_PROGRESS, DONE dışında bir değer)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_400_DURUM))),
            @ApiResponse(responseCode = "404", description = "Bu numarada bir görev yok",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_404)))
    })
    public TaskResponse updateStatus(
            @Parameter(description = "Durumu değişecek görevin numarası", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TaskStatusRequest request) {
        return taskService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Görevi sil", description = "Görevi veritabanından kalıcı olarak siler.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Görev silindi (cevap gövdesi boştur)"),
            @ApiResponse(responseCode = "404", description = "Bu numarada bir görev yok",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ErrorResponse.ORNEK_404)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Silinecek görevin numarası", example = "1")
            @PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
