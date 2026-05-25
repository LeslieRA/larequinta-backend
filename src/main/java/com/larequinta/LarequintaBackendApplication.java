package com.larequinta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@EnableScheduling
@SpringBootApplication
public class LarequintaBackendApplication {

    public static void main(String[] args) {
        // ── Genera el hash ANTES de arrancar el servidor ──
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String hash = encoder.encode("Admin2024!");
        System.out.println("=== HASH GENERADO ===");
        System.out.println(hash);
        System.out.println("=====================");

        SpringApplication.run(LarequintaBackendApplication.class, args);
    }
}