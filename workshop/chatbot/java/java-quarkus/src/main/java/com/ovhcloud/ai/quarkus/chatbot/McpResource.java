package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the MCP client exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/mcp.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-43
public class McpResource {
  // Inject the AIMcpService service
  // quarkus-44

  // Declare a POST method with the "mcp" path
  // Call the generate method of the AIMcpService service
  // quarkus-45
}
