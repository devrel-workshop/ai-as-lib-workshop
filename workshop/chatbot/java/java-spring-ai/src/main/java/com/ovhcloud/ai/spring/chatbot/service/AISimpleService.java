package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to send prompt to the LLM.
 * The service uses a ChatClient, the fluent API of Spring AI to call a chat model,
 * see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 */
// Declare the class as a Spring service
// spring-02
public class AISimpleService {

  // Build the ChatClient from the auto-configured builder, with the system message
  // spring-03

  // Send the user message and return the answer
  // spring-04
}
