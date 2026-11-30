package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.service.AIMcpService;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the MCP client exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/mcp.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://quarkus.io/guides/rest
 */
// quarkus-43
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class McpResource {
  // quarkus-44
  // Inject the AIMcpService service
  @Inject
  AIMcpService aiMcpService;

  // quarkus-45
  // Declare a POST method with the "mcp" path
  @Path("mcp")
  @POST
  public String ask(String description) {
    // Call the generate method of the AIMcpService service
    return aiMcpService.generate(description);
  }
}
