package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.agent.ImageSupervisor;

/**
 * Main entry for the supervisor exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/supervisor.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the supervisor's summary of the process.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-79
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class SupervisorController {

  // spring-80
  // Inject the ImageSupervisor agent through the constructor
  private final ImageSupervisor imageSupervisor;

  public SupervisorController(ImageSupervisor imageSupervisor) {
    this.imageSupervisor = imageSupervisor;
  }

  // spring-81
  // Declare a POST method with the "supervisor" path
  @PostMapping("supervisor")
  public String ask(@RequestBody String request) {
    // Call the invoke method of the ImageSupervisor agent
    return imageSupervisor.invoke(request);
  }
}
