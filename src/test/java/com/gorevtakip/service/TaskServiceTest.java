package com.gorevtakip.service;

import com.gorevtakip.dto.TaskRequest;
import com.gorevtakip.dto.TaskResponse;
import com.gorevtakip.entity.Task;
import com.gorevtakip.entity.TaskPriority;
import com.gorevtakip.entity.TaskStatus;
import com.gorevtakip.exception.TaskNotFoundException;
import com.gorevtakip.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Birim testi: Service'i veritabanı OLMADAN test eder.
 * Repository yerine Mockito ile sahte (mock) bir nesne kullanılır.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void create_durumVeOncelikVerilmezseVarsayilanlariKullanir() {
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse result = taskService.create(new TaskRequest("  Ödev yap  ", null, null, null, null));

        assertThat(result.title()).isEqualTo("Ödev yap"); // baştaki/sondaki boşluklar silinir
        assertThat(result.status()).isEqualTo(TaskStatus.TODO);
        assertThat(result.priority()).isEqualTo(TaskPriority.MEDIUM);
    }

    @Test
    void getById_gorevYoksaTaskNotFoundExceptionFirlatir() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateStatus_sadeceDurumuDegistirir() {
        Task task = new Task("Rapor", "açıklama", TaskStatus.TODO, TaskPriority.HIGH, null);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.saveAndFlush(task)).thenReturn(task);

        TaskResponse result = taskService.updateStatus(1L, TaskStatus.DONE);

        assertThat(result.status()).isEqualTo(TaskStatus.DONE);
        assertThat(result.title()).isEqualTo("Rapor");
        assertThat(result.priority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void delete_gorevYoksaSilmeyeCalismaz() {
        when(taskRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.delete(5L)).isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).deleteById(any());
    }
}
