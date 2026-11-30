package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.stereotype.Service;

/**
 * Service to ask the LLM to create an image with a tool reached through MCP.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Give it the tools of the MCP client connections, see
 * https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/mcp/client/modern.html
 * The MCP client connects to the MCP server of this same application, which
 * publishes the generateImage tool of the ImageGenTools class.
 */
// spring-50
// Declare the class as a Spring service
@Service
public class AIMcpService {

  // spring-51
  // Build the ChatClient with the system message and the tools of the MCP client
  private final ChatClient chatClient;

  public AIMcpService(ChatClient.Builder chatClientBuilder, SyncMcpToolCallbackProvider mcpTools) {
    this.chatClient = chatClientBuilder
        .defaultSystem("""
            You are an expert of using the Stable Diffusion XL model.
            You can use the generateImage function that takes as parameter the prompt
            (you can optimize it) and the negative prompt (you need to create it from the optimized user prompt).
            """)
        .defaultToolCallbacks(mcpTools)
        .build();
  }

  // spring-52
  // Send the description of the image and return the answer of the model
  public String generate(String description) {
    return chatClient.prompt()
        .user(user -> user
            .text("Create an image with stable diffusion XL following this description: {description}")
            .param("description", description))
        .call()
        .content();
  }
}
