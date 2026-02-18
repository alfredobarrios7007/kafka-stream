package com.conejosys.messages.service;

import com.conejosys.messages.config.KafkaConfig;
import com.conejosys.messages.dto.MessageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MessageProducerServiceTest {

    @Mock
    private KafkaTemplate<String, MessageRequest> kafkaTemplate;

    @InjectMocks
    private MessageProducerService producerService;

    @Test
    void send_shouldPublishMessageToKafkaTopic() {
        MessageRequest request = new MessageRequest("hello world");

        producerService.send(request);

        verify(kafkaTemplate).send(KafkaConfig.TOPIC_NAME, request);
    }
}
