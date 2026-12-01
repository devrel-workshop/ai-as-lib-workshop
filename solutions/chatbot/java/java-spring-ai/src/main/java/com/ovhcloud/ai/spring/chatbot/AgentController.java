package com.ovhcloud.ai.spring.chatbot;

import java.io.IOException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.agent.ImageLoopAgent;
import com.ovhcloud.ai.spring.chatbot.repository.Critique;

/**
 * Main entry for the agent loop exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/agent.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the last score and feedback of the critic.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-69
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class AgentController {

  // spring-70
  // Inject the ImageLoopAgent agent through the constructor
  private final ImageLoopAgent imageLoopAgent;

  public AgentController(ImageLoopAgent imageLoopAgent) {
    this.imageLoopAgent = imageLoopAgent;
  }

  // spring-71
  // Declare a POST method with the "agent" path
  @PostMapping("agent")
  public String ask(@RequestBody String userRequest) throws IOException {
    // Call the generate method of the ImageLoopAgent agent and return the last critique
    Critique critique = imageLoopAgent.generate(userRequest);
    return "Final score: %s - %s".formatted(critique.score(), critique.feedback());
  }
}
