package com.conejosys.messages.controller;

import com.conejosys.messages.dto.MessageRequest;
import com.conejosys.messages.entity.MessageEntity;
import com.conejosys.messages.repository.MessageRepository;
import com.conejosys.messages.service.MessageProducerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "Message publishing operations")
public class MessageController {

    private final MessageProducerService producerService;
    private final MessageRepository messageRepository;

    @Operation(summary = "Get all messages", description = "Retrieves all messages from the database")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Messages retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<MessageEntity>> getAllMessages() {
        log.info("Received GET /api/messages");
        List<MessageEntity> messages = messageRepository.findAll();
        return ResponseEntity.ok(messages);
    }

    @Operation(summary = "Send a message", description = "Publishes a message to the Kafka topic for asynchronous processing")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Message accepted for processing"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<Void> sendMessage(@RequestBody MessageRequest request) {
        log.info("Received POST /api/messages: {}", request.getMessage());
        producerService.send(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}
