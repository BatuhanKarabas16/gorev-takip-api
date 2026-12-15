package com.gorevtakip.repository;

import com.gorevtakip.entity.Task;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Veritabanı erişim katmanı.
 * JpaRepository'den türettiğimiz için save, findById, findAll, deleteById,
 * existsById gibi metotlar hazır gelir; SQL yazmamız gerekmez.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Durum ve önceliğe göre filtreler. Bir parametre null gelirse o filtre uygulanmaz.
     * Sonuçlar en yeni görev en üstte olacak şekilde sıralanır.
     */
    @Query("""
            SELECT t FROM Task t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
            ORDER BY t.createdAt DESC, t.id DESC
            """)
    List<Task> search(@Param("status") TaskStatus status,
                      @Param("priority") TaskPriority priority);
}
