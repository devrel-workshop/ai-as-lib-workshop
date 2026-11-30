package com.ovhcloud.ai.spring.chatbot;

/**
 * Main entry for the memory chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/memory.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, streamed.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
// spring-18
public class MemoryController {

  // Inject the AIMemoryService service through the constructor
  // spring-19

  // Declare a POST method with the "memory" path that streams the answer
  // spring-20

}
