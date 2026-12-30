package edu.io.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GoldRushApplication {
    public static void main(String[] args) {
        SpringApplication.run(GoldRushApplication.class, args);   // запускает Spring и веб-сервер на :8080
    }
}