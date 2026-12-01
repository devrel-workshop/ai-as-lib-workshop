package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

/**
 * Service to send prompt to the LLM, augmented with the content of a document.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Use the advisor of the RagAdvisorSupplier on each call, see
 * https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 */
// spring-26
// Declare the class as a Spring service
@Service
public class AIRagService {

  // spring-27
  // Build the ChatClient with the system message, and keep the supplier of the RAG advisor
  private final ChatClient chatClient;
  private final RagAdvisorSupplier ragAdvisorSupplier;

  public AIRagService(ChatClient.Builder chatClientBuilder, RagAdvisorSupplier ragAdvisorSupplier) {
    this.chatClient = chatClientBuilder
        .defaultSystem("You are a virtual assistant and your name is Nestor.")
        .build();
    this.ragAdvisorSupplier = ragAdvisorSupplier;
  }

  // spring-28
  // Send the user message with the RAG advisor and stream the answer
  public Flux<String> askAQuestion(String question) {
    return chatClient.prompt()
        .user(user -> user
            .text("Answer as best possible to the following question: {question}. The answer must be in a style of a virtual assistant.")
            .param("question", question))
        .advisors(ragAdvisorSupplier.get())
        .stream()
        .content();
  }
}
