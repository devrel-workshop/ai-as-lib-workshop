package com.ovhcloud.ai.quarkus.chatbot.agent;

import com.ovhcloud.ai.quarkus.chatbot.repository.SdxlPrompts;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI agent that creates, then refines with the critic's feedback, the Stable Diffusion XL prompts.
 * An agent is an AI service method annotated with @Agent: its outputKey is the name under which
 * its result is written in the AgenticScope, the state shared by the agents, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 * The @V annotations read the method parameters from that shared state.
 */
public interface PromptRefiner {
  // quarkus-48
  // Add the @SystemMessage, @UserMessage and @Agent annotations and the refinePrompt method
  @SystemMessage("""
      You are an expert prompt engineer for Stable Diffusion XL.
      Your job is to create or refine a detailed prompt and negative prompt for image generation.
      When given feedback from a critic, incorporate that feedback to improve the prompts.
      Respond with ONLY a JSON object (no markdown, no code fences) in this exact format:
      {"prompt": "detailed SDXL prompt here", "negativePrompt": "negative prompt here"}
      The prompt should be highly detailed with style, lighting, quality keywords.
      The negative prompt should exclude common artifacts and unwanted elements.
      """)
  @UserMessage("""
      User request: "{{userRequest}}"
      Previous critic feedback: "{{feedback}}"
      Create optimized Stable Diffusion XL prompts for this request.
      """)
  @Agent(description = "Creates or refines Stable Diffusion XL prompts from a user request and optional critic feedback", outputKey = "sdxlPrompts")
  SdxlPrompts refinePrompt(@V("userRequest") String userRequest, @V("feedback") String feedback);
}
