package com.conejosys.messages.service;

import com.conejosys.messages.config.KafkaConfig;
import com.conejosys.messages.dto.MessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProducerService {

    private final KafkaTemplate<String, MessageRequest> kafkaTemplate;

    public void send(MessageRequest request) {
        log.info("Sending message to Kafka topic '{}': {}", KafkaConfig.TOPIC_NAME, request.getMessage());
        kafkaTemplate.send(KafkaConfig.TOPIC_NAME, request);
    }
}
