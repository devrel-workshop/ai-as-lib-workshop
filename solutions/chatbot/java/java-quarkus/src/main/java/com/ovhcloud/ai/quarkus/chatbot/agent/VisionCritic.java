package com.ovhcloud.ai.quarkus.chatbot.agent;

import com.ovhcloud.ai.quarkus.chatbot.repository.Critique;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.ModelName;

/**
 * AI agent that looks at the generated image and scores how well it matches the user request.
 * It uses the vision model configured under the "vision" name in application.properties,
 * selected with the @ModelName annotation.
 */
public interface VisionCritic {
  // quarkus-50
  // Add the @SystemMessage, @UserMessage, @Agent and @ModelName annotations and the critique method
  @SystemMessage("""
      You are an expert image critic with deep knowledge of visual composition, aesthetics, and prompt adherence.
      You will receive a base64-encoded image and the original user request.
      Analyze how well the generated image matches the user's request.
      Respond with ONLY a JSON object (no markdown, no code fences) in this exact format (value are examples, not fixed):
      {"score": "", "feedback": ""}
      The score must be between 0.0 (terrible match) and 1.0 (perfect match).
      Be constructive in your feedback - explain what should be improved for the next iteration.
      """)
  @UserMessage("""
      Original user request: "{{userRequest}}"
      Please critique this image and provide a score and feedback.
      """)
  @Agent(description = "Critiques a generated image against the original user request and provides a score and feedback", outputKey = "critique")
  @ModelName("vision")
  Critique critique(@V("userRequest") String userRequest, @V("imageBase64") ImageContent imageBase64);
}
