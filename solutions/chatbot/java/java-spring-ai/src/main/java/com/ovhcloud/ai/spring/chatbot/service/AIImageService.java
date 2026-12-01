package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Service to ask the LLM to create an image.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Give it the ImageGenTools tools, see https://docs.spring.io/spring-ai/reference/api/tools.html
 * Set a system message explaining that the model must create a prompt and a
 * negative prompt for Stable Diffusion XL and use the generateImage tool.
 */
// spring-39
// Declare the class as a Spring service
@Service
public class AIImageService {

  // spring-40
  // Build the ChatClient with the system message and the image generation tool
  private final ChatClient chatClient;

  public AIImageService(ChatClient.Builder chatClientBuilder, ImageGenTools imageGenTools) {
    this.chatClient = chatClientBuilder
        .defaultSystem("""
            Your are an expert of using the Stable Diffusion XL model.
            You can use the generateImage function that takes as parameter the prompt
            (you can optimize it) and the negative prompt (you need to create it from the optimized user prompt).
            """)
        .defaultTools(imageGenTools)
        .build();
  }

  // spring-41
  // Send the description of the image and return the answer of the model
  public String generate(String description) {
    return chatClient.prompt()
        .user(user -> user
            .text("Create an image with stable diffusion XL following this description: {description}")
            .param("description", description))
        .call()
        .content();
  }
}
