package com.conejosys.messages;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"cnj-msg"})
@ActiveProfiles("test")
class MessagesApplicationTests {

	@Test
	void contextLoads() {
	}

}
