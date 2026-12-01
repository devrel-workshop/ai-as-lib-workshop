package com.ovhcloud.ai.spring.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// Register the StableDiffusionService HTTP service interface in the "sdxl" group
// spring-34
public class SpringChatbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringChatbotApplication.class, args);
    }
}
