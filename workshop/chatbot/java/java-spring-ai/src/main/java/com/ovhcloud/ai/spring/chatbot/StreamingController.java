package com.ovhcloud.ai.spring.chatbot;

/**
 * Main entry for the streaming chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/streaming.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, streamed.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html
 */
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
// spring-11
public class StreamingController {

  // Inject the AIStreamingService service through the constructor
  // spring-12

  // Declare a POST method with the "streaming" path that streams the answer
  // spring-13

}
