package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIMemoryService;

import reactor.core.publisher.Flux;

/**
 * Main entry for the memory chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/memory.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, streamed.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-18
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class MemoryController {

  // spring-19
  // Inject the AIMemoryService service through the constructor
  private final AIMemoryService aiMemoryService;

  public MemoryController(AIMemoryService aiMemoryService) {
    this.aiMemoryService = aiMemoryService;
  }

  // spring-20
  // Declare a POST method with the "memory" path that streams the answer
  @PostMapping("memory")
  public Flux<String> ask(@RequestBody String question) {
    // Call the askAQuestion method of the AIMemoryService service, always in the same session
    return aiMemoryService.askAQuestion(question, "user-one");
  }
}
