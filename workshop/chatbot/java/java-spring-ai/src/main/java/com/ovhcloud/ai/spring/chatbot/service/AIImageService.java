package com.ovhcloud.ai.spring.chatbot.service;

/**
 * Service to ask the LLM to create an image.
 * The service uses a ChatClient, see https://docs.spring.io/spring-ai/reference/api/chatclient.html
 * Give it the ImageGenTools tools, see https://docs.spring.io/spring-ai/reference/api/tools.html
 * Set a system message explaining that the model must create a prompt and a
 * negative prompt for Stable Diffusion XL and use the generateImage tool.
 */
// Declare the class as a Spring service
// spring-39
public class AIImageService {

  // Build the ChatClient with the system message and the image generation tool
  // spring-40

  // Send the description of the image and return the answer of the model
  // spring-41
}
