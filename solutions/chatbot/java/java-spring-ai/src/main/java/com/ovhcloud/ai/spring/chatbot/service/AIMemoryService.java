package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

/**
 * Service to send prompt to the LLM.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 * The chatbot must remember previous messages: each conversation is a session of the Spring AI Session API,
 * see https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/memory/session/index.html
 */
// spring-15
// Declare the class as a Spring service
@Service
public class AIMemoryService {

  // spring-16
  // Build the ChatClient with the system message and the session advisors, backed by an in-memory session store
  private final ChatClient chatClient;

  public AIMemoryService(ChatClient.Builder chatClientBuilder) {
    SessionService sessionService = DefaultSessionService.builder()
        .sessionRepository(InMemorySessionRepository.builder().build())
        .build();
    this.chatClient = chatClientBuilder
        .defaultSystem("You are a virtual assistant and your name is Nestor.")
        .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
        .build();
  }

  // spring-17
  // Send the user message in the session of the conversation and stream the answer
  public Flux<String> askAQuestion(String question, String sessionId) {
    return chatClient.prompt()
        .user(user -> user
            .text("Answer as best possible to the following question: {question}. The answer must be in a style of a virtual assistant.")
            .param("question", question))
        .advisors(SessionAdvisors.session(sessionId))
        .stream()
        .content();
  }
}
