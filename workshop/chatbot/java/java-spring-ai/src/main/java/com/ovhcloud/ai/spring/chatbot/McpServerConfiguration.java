package com.ovhcloud.ai.spring.chatbot;

import org.springframework.context.annotation.Configuration;

/**
 * Tools published by the MCP server of the application.
 * The MCP server publishes the ToolCallbackProvider beans of the application as MCP tools:
 * the @Tool method of the ImageGenTools class of Module 5 becomes an MCP tool, with no new code.
 * see https://docs.spring.io/spring-ai/reference/api/mcp/mcp-modern-server-boot-starter-docs.html
 */
@Configuration
public class McpServerConfiguration {

  // Publish the @Tool methods of ImageGenTools
  // spring-47
}
