package com.ovhcloud.ai.spring.chatbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ovhcloud.ai.spring.chatbot.service.AIMcpService;

/**
 * Main entry for the MCP client exercise.
 * The goal is to have an endpoint as following : http://localhost:8080/chatbot/mcp.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
// spring-53
// Declare a REST controller with a base path for the endpoints. call it "chatbot"
@RestController
@RequestMapping("/chatbot")
public class McpController {

  // spring-54
  // Inject the AIMcpService service through the constructor
  private final AIMcpService aiMcpService;

  public McpController(AIMcpService aiMcpService) {
    this.aiMcpService = aiMcpService;
  }

  // spring-55
  // Declare a POST method with the "mcp" path
  @PostMapping("mcp")
  public String ask(@RequestBody String description) {
    // Call the generate method of the AIMcpService service
    return aiMcpService.generate(description);
  }
}
