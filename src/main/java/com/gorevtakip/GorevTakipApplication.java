package com.gorevtakip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Uygulamanın giriş noktası.
 * @SpringBootApplication; bu paketin altındaki tüm @Component, @Service,
 * @Repository, @RestController sınıflarını bulur ve otomatik ayarları açar.
 */
@SpringBootApplication
public class GorevTakipApplication {

    public static void main(String[] args) {
        SpringApplication.run(GorevTakipApplication.class, args);
    }
}
