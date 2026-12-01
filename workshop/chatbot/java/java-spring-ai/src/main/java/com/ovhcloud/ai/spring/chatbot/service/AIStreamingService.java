package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to send prompt to the LLM.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 */
// Declare the class as a Spring service
// spring-08
public class AIStreamingService {

  // Build the ChatClient from the auto-configured builder, with the system message
  // spring-09

  // Send the user message and stream the answer
  // spring-10
}
