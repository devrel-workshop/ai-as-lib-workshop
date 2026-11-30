package com.ovhcloud.ai.quarkus.chatbot.service;

/**
 * Service to ask the LLM to create an image.
 * The service use the RegisterAiService annotation, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html
 * Give it the ImageGenTools tools, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html
 * Set a system message explaining that the model must create a prompt and a
 * negative prompt for Stable Diffusion XL and use the generateImage tool.
 */
// add class annotation here
// quarkus-33
public interface AIImageService {
  // Set the System and User message
  // quarkus-34
}
