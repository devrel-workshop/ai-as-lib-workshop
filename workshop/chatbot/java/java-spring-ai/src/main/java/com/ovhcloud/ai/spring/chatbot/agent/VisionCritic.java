package com.ovhcloud.ai.spring.chatbot.agent;

/**
 * AI agent that looks at the generated image and scores how well it matches the user request.
 * It uses the vision model configured under workshop.vision.model in application.properties:
 * the same AI Endpoints connection as the other agents, with another model name.
 * see https://docs.spring.io/spring-ai/reference/api/multimodality.html
 */
// Declare the class as a Spring component
// spring-63
public class VisionCritic {

  // Build the ChatClient on the vision model, with the role of the agent as system message
  // spring-64

  // Send the user request with the image, and map the JSON answer onto Critique
  // spring-65
}
