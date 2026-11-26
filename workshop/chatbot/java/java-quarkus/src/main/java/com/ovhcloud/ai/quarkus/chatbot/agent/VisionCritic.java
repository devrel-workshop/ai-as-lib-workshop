package com.ovhcloud.ai.quarkus.chatbot.agent;

/**
 * AI agent that looks at the generated image and scores how well it matches the user request.
 * It uses the vision model configured under the "vision" name in application.properties,
 * selected with the @ModelName annotation.
 */
public interface VisionCritic {
  // Add the @SystemMessage, @UserMessage, @Agent and @ModelName annotations and the critique method
  // quarkus-50
}
