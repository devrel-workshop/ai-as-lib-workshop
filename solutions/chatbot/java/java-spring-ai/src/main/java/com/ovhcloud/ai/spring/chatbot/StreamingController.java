package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIStreamingService;

import reactor.core.publisher.Flux;

/**
 * Main entry for the streaming chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/streaming.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, streamed.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html
 */
// spring-11
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class StreamingController {

  // spring-12
  // Inject the AIStreamingService service through the constructor
  private final AIStreamingService aiStreamingService;

  public StreamingController(AIStreamingService aiStreamingService) {
    this.aiStreamingService = aiStreamingService;
  }

  // spring-13
  // Declare a POST method with the "streaming" path that streams the answer
  @PostMapping("streaming")
  public Flux<String> ask(@RequestBody String question) {
    // Call the askAQuestion method of the AIStreamingService service and return the stream
    return aiStreamingService.askAQuestion(question);
  }
}
