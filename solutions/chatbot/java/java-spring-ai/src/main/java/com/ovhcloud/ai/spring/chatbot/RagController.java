package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIRagService;

import reactor.core.publisher.Flux;

/**
 * Main entry for the RAG chatbot exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/rag.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, based on the indexed document.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-29
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class RagController {

  // spring-30
  // Inject the AIRagService service through the constructor
  private final AIRagService aiRagService;

  public RagController(AIRagService aiRagService) {
    this.aiRagService = aiRagService;
  }

  // spring-31
  // Declare a POST method with the "rag" path that streams the answer
  @PostMapping("rag")
  public Flux<String> ask(@RequestBody String question) {
    // Call the askAQuestion method of the AIRagService service and stream the answer
    return aiRagService.askAQuestion(question);
  }
}
