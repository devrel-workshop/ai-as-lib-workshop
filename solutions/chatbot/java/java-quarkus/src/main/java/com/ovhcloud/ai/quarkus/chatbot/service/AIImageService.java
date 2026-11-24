package com.ovhcloud.ai.quarkus.chatbot.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

/**
 * Service to ask the LLM to create an image.
 * The service use the RegisterAiService annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html
 * Give it the ImageGenTools tools, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html
 * Set a system message explaining that the model must create a prompt and a
 * negative prompt for Stable Diffusion XL and use the generateImage tool.
 */
// quarkus-33
// add class annotation here
@RegisterAiService(tools = ImageGenTools.class)
public interface AIImageService {
  // quarkus-34
  // Set the System and User message
  @SystemMessage("""
      Your are an expert of using the Stable Diffusion XL model.
      You can use the generateImage function that takes as parameter the prompt
      (you can optimize it) and the negative prompt (you need to create it from the optimized user prompt).
      """)
  @UserMessage("Create an image with stable diffusion XL following this description: {description}")
  String generate(String description);
}
