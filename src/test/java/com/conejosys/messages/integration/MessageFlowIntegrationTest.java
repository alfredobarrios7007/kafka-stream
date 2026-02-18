package com.conejosys.messages.integration;

import com.conejosys.messages.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = {"cnj-msg"})
@ActiveProfiles("test")
class MessageFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageRepository messageRepository;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
    }

    @Test
    void fullFlow_postMessage_shouldBeConsumedAndSavedToDb() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"integration test message\"}"))
                .andExpect(status().isAccepted());

        await().atMost(10, SECONDS).untilAsserted(() -> {
            var messages = messageRepository.findAll();
            assertEquals(1, messages.size());
            assertEquals("integration test message", messages.getFirst().getMessage());
        });
    }

    @Test
    void getAllMessages_shouldReturnSavedMessages() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"get test message\"}"))
                .andExpect(status().isAccepted());

        await().atMost(10, SECONDS).untilAsserted(() ->
                assertEquals(1, messageRepository.count())
        );

        mockMvc.perform(get("/api/messages")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("get test message"));
    }
}
