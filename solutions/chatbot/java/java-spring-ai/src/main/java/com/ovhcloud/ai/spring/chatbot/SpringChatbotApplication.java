package com.ovhcloud.ai.spring.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.service.registry.ImportHttpServices;

import com.ovhcloud.ai.spring.chatbot.service.StableDiffusionService;

@SpringBootApplication
// spring-34
// Register the StableDiffusionService HTTP service interface in the "sdxl" group
@ImportHttpServices(group = "sdxl", types = StableDiffusionService.class)
public class SpringChatbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringChatbotApplication.class, args);
    }
}
