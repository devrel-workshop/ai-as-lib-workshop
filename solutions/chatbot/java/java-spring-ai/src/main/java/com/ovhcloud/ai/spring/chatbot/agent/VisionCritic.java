package com.ovhcloud.ai.spring.chatbot.agent;

import java.nio.file.Path;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

import com.ovhcloud.ai.spring.chatbot.repository.Critique;

/**
 * AI agent that looks at the generated image and scores how well it matches the user request.
 * It uses the vision model configured under workshop.vision.model in application.properties:
 * the same AI Endpoints connection as the other agents, with another model name.
 * see https://docs.spring.io/spring-ai/reference/api/multimodality.html
 */
// spring-63
// Declare the class as a Spring component
@Component
public class VisionCritic {

  // spring-64
  // Build the ChatClient on the vision model, with the role of the agent as system message
  private final ChatClient chatClient;

  public VisionCritic(ChatClient.Builder chatClientBuilder, @Value("${workshop.vision.model}") String visionModel) {
    this.chatClient = chatClientBuilder
        .defaultOptions(OpenAiChatOptions.builder()
            .model(visionModel)
            .temperature(0.0))
        .defaultSystem("""
            You are an expert image critic with deep knowledge of visual composition, aesthetics, and prompt adherence.
            You will receive an image and the original user request.
            Analyze how well the generated image matches the user's request.
            Respond with ONLY a JSON object (no markdown, no code fences) with two fields:
            "score", a number between 0.0 (terrible match) and 1.0 (perfect match), and "feedback", a string.
            Be constructive in your feedback - explain what should be improved for the next iteration.
            """)
        .build();
  }

  // spring-65
  // Send the user request with the image, and map the JSON answer onto Critique
  public Critique critique(String userRequest, Path image) {
    return chatClient.prompt()
        .user(user -> user
            .text("""
                Original user request: "{userRequest}"
                Please critique this image and provide a score and feedback.
                """)
            .param("userRequest", userRequest)
            .media(MimeTypeUtils.IMAGE_JPEG, new FileSystemResource(image)))
        .call()
        .entity(Critique.class);
  }
}
