package com.ovhcloud.ai.spring.chatbot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole application context: a missing bean or a wrong property fails here, at build time.
 * No model is called: bin/preflight.sh runs it with dummy AI Endpoints values.
 */
@SpringBootTest
class SpringChatbotApplicationTests {

    @Test
    void contextLoads() {
    }
}
