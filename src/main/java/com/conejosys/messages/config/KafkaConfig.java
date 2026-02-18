package com.conejosys.messages.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration

public class KafkaConfig {

    public static final String TOPIC_NAME = "cnj-msg";

    @Bean
    public NewTopic messagesTopic() {
        return new NewTopic(TOPIC_NAME, 1, (short) 1);
    }
}
