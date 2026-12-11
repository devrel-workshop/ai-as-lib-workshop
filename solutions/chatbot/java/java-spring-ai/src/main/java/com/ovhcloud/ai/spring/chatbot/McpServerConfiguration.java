package com.ovhcloud.ai.spring.chatbot;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ovhcloud.ai.spring.chatbot.service.ImageGenTools;

/**
 * Tools published by the MCP server of the application.
 * The MCP server publishes the ToolCallbackProvider beans of the application as MCP tools:
 * the @Tool method of the ImageGenTools class of Module 5 becomes an MCP tool, with no new code.
 * see https://docs.spring.io/spring-ai/reference/api/mcp/mcp-modern-server-boot-starter-docs.html
 */
@Configuration
public class McpServerConfiguration {

  // spring-47
  // Publish the @Tool methods of ImageGenTools
  @Bean
  ToolCallbackProvider imageTools(ImageGenTools imageGenTools) {
    return MethodToolCallbackProvider.builder()
        .toolObjects(imageGenTools)
        .build();
  }
}
