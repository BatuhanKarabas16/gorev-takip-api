package com.gorevtakip.config;

import com.gorevtakip.entity.Task;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import com.gorevtakip.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Uygulama açılırken veritabanı boşsa örnek görevler ekler (sunumda boş liste görmemek için).
 * application.properties içinde app.seed-data=false yapılırsa çalışmaz.
 */
@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final TaskRepository taskRepository;

    public DataSeeder(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run(String... args) {
        if (taskRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        taskRepository.saveAll(List.of(
                new Task("Proje iskeletini kur", "Spring Boot projesini oluştur ve GitHub'a yükle",
                        TaskStatus.DONE, TaskPriority.HIGH, today.minusDays(3)),
                new Task("Controller katmanını yaz", "CRUD uç noktalarını ekle",
                        TaskStatus.IN_PROGRESS, TaskPriority.HIGH, today.plusDays(2)),
                new Task("README hazırla", "Kurulum ve kullanım adımlarını yaz",
                        TaskStatus.TODO, TaskPriority.MEDIUM, today.plusDays(5)),
                new Task("Sunum provası", null,
                        TaskStatus.TODO, TaskPriority.LOW, today.plusDays(7))
        ));
    }
}
