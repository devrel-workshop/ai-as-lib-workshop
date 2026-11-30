package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to send prompt to the LLM, augmented with the content of a document.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Use the advisor of the RagAdvisorSupplier on each call, see
 * https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
 * Set a system message to indicate that this a virtual assistant named Nestor
 * Set a user message to answer to questions.
 * The response must be in a streaming mode.
 */
// Declare the class as a Spring service
// spring-26
public class AIRagService {

  // Build the ChatClient with the system message, and keep the supplier of the RAG advisor
  // spring-27

  // Send the user message with the RAG advisor and stream the answer
  // spring-28
}
