package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to send prompt to the LLM.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 * The chatbot must remember previous messages: each conversation is a session of the Spring AI Session API,
 * see https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/memory/session/index.html
 */
// Declare the class as a Spring service
// spring-15
public class AIMemoryService {

  // Build the ChatClient with the system message and the session advisors, backed by an in-memory session store
  // spring-16

  // Send the user message in the session of the conversation and stream the answer
  // spring-17
}
