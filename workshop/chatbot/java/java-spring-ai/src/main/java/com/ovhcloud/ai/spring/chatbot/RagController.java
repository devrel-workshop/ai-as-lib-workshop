package com.ovhcloud.ai.spring.chatbot;

/**
 * Main entry for the RAG chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/rag.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, based on the indexed document.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
// spring-29
public class RagController {

  // Inject the AIRagService service through the constructor
  // spring-30

  // Declare a POST method with the "rag" path that streams the answer
  // spring-31

}
