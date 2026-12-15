package com.gorevtakip.exception;

/** İstenen id'ye sahip görev bulunamadığında fırlatılır; 404 cevabına dönüşür. */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Görev bulunamadı: id=" + id);
    }
}
