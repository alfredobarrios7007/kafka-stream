package com.conejosys.messages.consumer;

import com.conejosys.messages.dto.MessageRequest;
import com.conejosys.messages.entity.MessageEntity;
import com.conejosys.messages.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MessageConsumerTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageConsumer messageConsumer;

    @Captor
    private ArgumentCaptor<MessageEntity> entityCaptor;

    @Test
    void consume_shouldSaveMessageWithUuidAndCorrectContent() {
        MessageRequest request = new MessageRequest("test message");

        messageConsumer.consume(request);

        verify(messageRepository).save(entityCaptor.capture());
        MessageEntity saved = entityCaptor.getValue();

        assertNotNull(saved.getId());
        assertEquals(36, saved.getId().length()); // UUID string length
        assertEquals("test message", saved.getMessage());
        assertNotNull(saved.getDtReceived());
    }
}
