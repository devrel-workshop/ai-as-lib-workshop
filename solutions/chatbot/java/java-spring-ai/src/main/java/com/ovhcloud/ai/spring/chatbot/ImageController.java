package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIImageService;

/**
 * Main entry for the function calling exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/image.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-42
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class ImageController {

  // spring-43
  // Inject the AIImageService service through the constructor
  private final AIImageService aiImageService;

  public ImageController(AIImageService aiImageService) {
    this.aiImageService = aiImageService;
  }

  // spring-44
  // Declare a POST method with the "image" path
  @PostMapping("image")
  public String ask(@RequestBody String description) {
    // Call the generate method of the AIImageService service
    return aiImageService.generate(description);
  }
}
