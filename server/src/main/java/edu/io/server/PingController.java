package edu.io.server;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                          // «этот класс отвечает на HTTP-запросы, ответ — JSON»
public class PingController {

    public record Ping(String status, String game) { }

    @GetMapping("/api/ping")             // «на GET-запрос по адресу /api/ping вызови этот метод»
    public Ping ping() {
        return new Ping("ok", "Gold Rush");        // ① что вернуть: статус "ok" и название игры "Gold Rush"
    }
}