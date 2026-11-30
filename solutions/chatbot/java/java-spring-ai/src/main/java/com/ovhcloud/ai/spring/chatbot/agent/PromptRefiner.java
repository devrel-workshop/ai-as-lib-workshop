package com.ovhcloud.ai.spring.chatbot.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import com.ovhcloud.ai.spring.chatbot.repository.SdxlPrompts;

/**
 * AI agent that creates, then refines with the critic's feedback, the Stable Diffusion XL prompts.
 * An agent is a ChatClient with a single role: its system message gives the role,
 * and entity() maps the JSON answer of the model onto a record,
 * see https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html
 */
// spring-57
// Declare the class as a Spring component
@Component
public class PromptRefiner {

  // spring-58
  // Build the ChatClient with the role of the agent as system message
  private final ChatClient chatClient;

  public PromptRefiner(ChatClient.Builder chatClientBuilder) {
    this.chatClient = chatClientBuilder
        .defaultSystem("""
            You are an expert prompt engineer for Stable Diffusion XL.
            Your job is to create or refine a detailed prompt and negative prompt for image generation.
            When given feedback from a critic, incorporate that feedback to improve the prompts.
            Respond with ONLY a JSON object (no markdown, no code fences) with two string fields:
            "prompt", the detailed SDXL prompt, and "negativePrompt", the negative prompt.
            The prompt should be highly detailed with style, lighting, quality keywords.
            The negative prompt should exclude common artifacts and unwanted elements.
            """)
        .build();
  }

  // spring-59
  // Send the user request and the feedback, and map the JSON answer onto SdxlPrompts
  public SdxlPrompts refinePrompt(String userRequest, String feedback) {
    return chatClient.prompt()
        .user(user -> user
            .text("""
                User request: "{userRequest}"
                Previous critic feedback: "{feedback}"
                Create optimized Stable Diffusion XL prompts for this request.
                """)
            .param("userRequest", userRequest)
            .param("feedback", feedback))
        .call()
        .entity(SdxlPrompts.class);
  }
}
