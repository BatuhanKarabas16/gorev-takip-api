package com.gorevtakip.controller;

import com.gorevtakip.repository.TaskRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Entegrasyon testi: uygulamanın tamamını (Controller → Service → Repository → H2)
 * ayağa kaldırır ve gerçek HTTP istekleri gibi istekler gönderir.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void temizle() {
        taskRepository.deleteAll(); // Her test boş veritabanıyla başlar
    }

    private long gorevEkle(String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test
    void tamCrudAkisi() throws Exception {
        // 1) POST → 201 Created + Location başlığı
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Rapor hazırla","description":"Dönem sonu","priority":"HIGH","dueDate":"2026-12-15"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/tasks/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-15"));

        long id = taskRepository.findAll().get(0).getId();

        // 2) GET listesi ve tek kayıt → 200 OK
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/tasks/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Rapor hazırla"));

        // 3) PUT → 200 OK, tüm alanlar değişir
        mockMvc.perform(put("/api/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Rapor hazırla (v2)","status":"IN_PROGRESS","priority":"LOW"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Rapor hazırla (v2)"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.description").doesNotExist());

        // 4) PATCH → sadece durum değişir
        mockMvc.perform(patch("/api/tasks/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.priority").value("LOW"));

        // 5) DELETE → 204, sonra GET → 404
        mockMvc.perform(delete("/api/tasks/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/tasks/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void listeDurumVeOncelikeGoreFiltrelenir() throws Exception {
        gorevEkle("{\"title\":\"A\",\"status\":\"DONE\",\"priority\":\"HIGH\"}");
        gorevEkle("{\"title\":\"B\",\"status\":\"TODO\",\"priority\":\"HIGH\"}");
        gorevEkle("{\"title\":\"C\",\"status\":\"TODO\",\"priority\":\"LOW\"}");

        mockMvc.perform(get("/api/tasks").param("status", "TODO"))
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/tasks").param("priority", "HIGH"))
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/tasks").param("status", "TODO").param("priority", "HIGH"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("B"));
    }

    @Test
    void bosBaslik400VeAlanHatasiDoner() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.title").value("Başlık boş olamaz"));
    }

    @Test
    void gecersizDurumDegeri400Doner() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"X\",\"status\":\"BITTI\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/tasks").param("status", "BITTI"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("status")));
    }

    @Test
    void olmayanGorev404Doner() throws Exception {
        mockMvc.perform(get("/api/tasks/{id}", 12345))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Görev bulunamadı: id=12345"));
        mockMvc.perform(delete("/api/tasks/{id}", 12345))
                .andExpect(status().isNotFound());
    }
}
