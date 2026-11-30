package com.ovhcloud.ai.quarkus.chatbot.service;

/**
 * Service to ask the LLM to create an image with a tool reached through MCP.
 * The service use the RegisterAiService annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html
 * Give it the tools of the "image" MCP client with the McpToolBox annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html
 * The MCP client connects to the MCP server of this same application, which
 * publishes the generateImage tool of the ImageGenTools class.
 */
// add class annotation here
// quarkus-41
public interface AIMcpService {
  // Set the System and User message, and the MCP client to use
  // quarkus-42
}
