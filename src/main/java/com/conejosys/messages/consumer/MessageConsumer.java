package com.conejosys.messages.consumer;

import com.conejosys.messages.config.KafkaConfig;
import com.conejosys.messages.dto.MessageRequest;
import com.conejosys.messages.entity.MessageEntity;
import com.conejosys.messages.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageConsumer {

    private final MessageRepository messageRepository;

    @KafkaListener(topics = KafkaConfig.TOPIC_NAME, groupId = "messages-group")
    public void consume(MessageRequest request) {
        log.info("Received message from Kafka: {}", request.getMessage());

        MessageEntity entity = new MessageEntity(
                UUID.randomUUID().toString(),
                request.getMessage(),
                LocalDateTime.now()
        );

        messageRepository.save(entity);
        log.info("Message saved to database with id: {}", entity.getId());
    }
}
