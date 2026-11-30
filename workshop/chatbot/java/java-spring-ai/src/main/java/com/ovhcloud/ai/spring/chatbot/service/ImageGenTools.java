package com.ovhcloud.ai.spring.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tool the LLM can call to generate images with Stable Diffusion XL.
 * The steps to create your image generation tool:
 *   - declare the class as a Spring component so that the AI service can use it,
 *   - define the tool and its parameters thanks to the @Tool and @ToolParam annotations from Spring AI
 *     (see https://docs.spring.io/spring-ai/reference/api/tools.html),
 *   - call Stable Diffusion XL with the HTTP service client and write the image file.
 */
// Declare the class as a Spring component
// spring-35
public class ImageGenTools {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenTools.class);

  // Inject the Stable Diffusion XL HTTP service client through the constructor
  // spring-36

  // Define the tool using the @Tool annotation
  // spring-37
}
