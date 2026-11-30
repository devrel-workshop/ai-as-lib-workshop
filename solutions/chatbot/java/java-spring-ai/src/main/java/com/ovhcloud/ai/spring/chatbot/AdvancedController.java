package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIAdvancedService;

import reactor.core.publisher.Flux;

/**
 * Main entry for the streaming chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/advanced.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, streamed.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html
 */
// spring-11
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class AdvancedController {

  // spring-12
  // Inject the AIAdvancedService service through the constructor
  private final AIAdvancedService aiAdvancedService;

  public AdvancedController(AIAdvancedService aiAdvancedService) {
    this.aiAdvancedService = aiAdvancedService;
  }

  // spring-13
  // Declare a POST method with the "advanced" path that streams the answer
  @PostMapping("advanced")
  public Flux<String> ask(@RequestBody String question) {
    // Call the askAQuestion method of the AIAdvancedService service and return the stream
    return aiAdvancedService.askAQuestion(question);
  }
}
