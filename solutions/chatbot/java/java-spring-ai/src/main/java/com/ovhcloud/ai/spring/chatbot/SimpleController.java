package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AISimpleService;

/**
 * Main entry for the simple chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/simple.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-05
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class SimpleController {

  // spring-06
  // Inject the AISimpleService service through the constructor
  private final AISimpleService aiSimpleService;

  public SimpleController(AISimpleService aiSimpleService) {
    this.aiSimpleService = aiSimpleService;
  }

  // spring-07
  // Declare a POST method with the "simple" path
  @PostMapping("simple")
  public String ask(@RequestBody String question) {
    // Call the askAQuestion method of the AISimpleService service
    return aiSimpleService.askAQuestion(question);
  }
}
