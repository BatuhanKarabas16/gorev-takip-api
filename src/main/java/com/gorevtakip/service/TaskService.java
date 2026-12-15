package com.gorevtakip.service;

import com.gorevtakip.dto.TaskRequest;
import com.gorevtakip.dto.TaskResponse;
import com.gorevtakip.entity.Task;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import com.gorevtakip.exception.TaskNotFoundException;
import com.gorevtakip.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * İş mantığı katmanı. Controller HTTP ile, Repository veritabanı ile ilgilenir;
 * kuralların (varsayılan değerler, "bulunamadı" kontrolü vb.) yeri burasıdır.
 */
@Service
@Transactional(readOnly = true) // Varsayılan: sadece okuma. Yazan metotlar aşağıda ayrıca işaretli.
public class TaskService {

    private final TaskRepository taskRepository;

    // Constructor injection: Spring, TaskRepository nesnesini buraya kendisi verir.
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<TaskResponse> getAll(TaskStatus status, TaskPriority priority) {
        return taskRepository.search(status, priority).stream()
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse getById(Long id) {
        return TaskResponse.from(findTask(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = new Task(
                request.title().trim(),
                request.description(),
                request.status() != null ? request.status() : TaskStatus.TODO,
                request.priority() != null ? request.priority() : TaskPriority.MEDIUM,
                request.dueDate()
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    /** PUT: görevin tüm alanlarını gönderilen değerlerle değiştirir. */
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = findTask(id);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setStatus(request.status() != null ? request.status() : TaskStatus.TODO);
        task.setPriority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM);
        task.setDueDate(request.dueDate());
        // save() çağırmaya gerek yok: @Transactional metot bitince Hibernate değişikliği kendisi kaydeder.
        // Yine de açık olsun diye çağırıyoruz ve güncel updatedAt değerini almak için flush ediyoruz.
        return TaskResponse.from(taskRepository.saveAndFlush(task));
    }

    /** PATCH: sadece durumu değiştirir. */
    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus status) {
        Task task = findTask(id);
        task.setStatus(status);
        return TaskResponse.from(taskRepository.saveAndFlush(task));
    }

    @Transactional
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
