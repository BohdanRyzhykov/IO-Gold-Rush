package edu.io.server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PingController.class)   // поднять ТОЛЬКО веб-слой с этим контроллером (быстро, без всего приложения)
class PingControllerTest {

    @Autowired                       // «Spring, дай мне готовый объект MockMvc»
    MockMvc mvc;                     // имитирует HTTP-запросы без настоящего сервера

    @Test
    void ping_returns_ok() throws Exception {
        mvc.perform(get("/api/ping"))                          // «отправить» GET /api/ping
                .andExpect(status().isOk())                    // ответ 200 OK
                .andExpect(jsonPath("$.status").value("ok"))   // в JSON поле status = "ok"
                .andExpect(jsonPath("$.game").value("Gold Rush"));
    }
}