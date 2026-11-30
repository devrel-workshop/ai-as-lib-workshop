package com.ovhcloud.ai.quarkus.chatbot.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;

/**
 * Service to ask the LLM to create an image with a tool reached through MCP.
 * The service use the RegisterAiService annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html
 * Give it the tools of the "image" MCP client with the McpToolBox annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html
 * The MCP client connects to the MCP server of this same application, which
 * publishes the generateImage tool of the ImageGenTools class.
 */
// quarkus-41
// add class annotation here
@RegisterAiService
public interface AIMcpService {
  // quarkus-42
  // Set the System and User message, and the MCP client to use
  @SystemMessage("""
      You are an expert of using the Stable Diffusion XL model.
      You can use the generateImage function that takes as parameter the prompt
      (you can optimize it) and the negative prompt (you need to create it from the optimized user prompt).
      """)
  @UserMessage("Create an image with stable diffusion XL following this description: {description}")
  @McpToolBox("image")
  String generate(String description);
}
