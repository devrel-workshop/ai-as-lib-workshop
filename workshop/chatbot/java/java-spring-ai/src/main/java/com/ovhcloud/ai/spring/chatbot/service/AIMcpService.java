package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to ask the LLM to create an image with a tool reached through MCP.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Give it the tools of the MCP client connections, see
 * https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html
 * The MCP client connects to the MCP server of this same application, which
 * publishes the generateImage tool of the ImageGenTools class.
 */
// Declare the class as a Spring service
// spring-50
public class AIMcpService {

  // Build the ChatClient with the system message and the tools of the MCP client
  // spring-51

  // Send the description of the image and return the answer of the model
  // spring-52
}
