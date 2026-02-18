package com.conejosys.messages.controller;

import com.conejosys.messages.config.SecurityConfig;
import com.conejosys.messages.entity.MessageEntity;
import com.conejosys.messages.repository.MessageRepository;
import com.conejosys.messages.service.MessageProducerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageController.class)
@Import(SecurityConfig.class)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageProducerService producerService;

    @MockitoBean
    private MessageRepository messageRepository;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void postMessage_shouldReturn202Accepted() throws Exception {
        mockMvc.perform(post("/api/messages")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"hello world\"}"))
                .andExpect(status().isAccepted());

        verify(producerService).send(any());
    }

    @Test
    void getAllMessages_shouldReturn200WithMessages() throws Exception {
        MessageEntity entity = new MessageEntity("abc-123", "test message", LocalDateTime.of(2026, 1, 1, 12, 0));
        when(messageRepository.findAll()).thenReturn(List.of(entity));

        mockMvc.perform(get("/api/messages")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("abc-123"))
                .andExpect(jsonPath("$[0].message").value("test message"));
    }

    @Test
    void getAllMessages_shouldReturn200WithEmptyList() throws Exception {
        when(messageRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/messages")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void unauthenticatedRequest_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/messages"))
                .andExpect(status().isUnauthorized());
    }
}
