package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

/**
 * Service to send prompt to the LLM.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 */
// spring-08
// Declare the class as a Spring service
@Service
public class AIStreamingService {

  // spring-09
  // Build the ChatClient from the auto-configured builder, with the system message
  private final ChatClient chatClient;

  public AIStreamingService(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder
        .defaultSystem("You are a virtual assistant and your name is Nestor.")
        .build();
  }

  // spring-10
  // Send the user message and stream the answer
  public Flux<String> askAQuestion(String question) {
    return chatClient.prompt()
        .user(user -> user
            .text("Answer as best possible to the following question: {question}. The answer must be in a style of a virtual assistant.")
            .param("question", question))
        .stream()
        .content();
  }
}
