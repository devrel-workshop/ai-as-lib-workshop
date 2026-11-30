package com.ovhcloud.ai.spring.chatbot.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.ovhcloud.ai.spring.chatbot.repository.SDPayload;

/**
 * Tool the LLM can call to generate images with Stable Diffusion XL.
 * The steps to create your image generation tool:
 *   - declare the class as a Spring component so that the AI service can use it,
 *   - define the tool and its parameters thanks to the @Tool and @ToolParam annotations from Spring AI
 *     (see https://docs.spring.io/spring-ai/reference/api/tools.html),
 *   - call Stable Diffusion XL with the HTTP service client and write the image file.
 */
// spring-35
// Declare the class as a Spring component
@Component
public class ImageGenTools {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenTools.class);

  // spring-36
  // Inject the Stable Diffusion XL HTTP service client through the constructor
  private final StableDiffusionService stableDiffusionService;

  public ImageGenTools(StableDiffusionService stableDiffusionService) {
    this.stableDiffusionService = stableDiffusionService;
  }

  // spring-37
  // Define the tool using the @Tool annotation
  @Tool(description = "Tool to create an image with Stable Diffusion XL given a prompt and a negative prompt.")
  public String generateImage(@ToolParam(description = "Prompt that explains the image") String prompt,
      @ToolParam(description = "Negative prompt that explains what the image must not contains") String negativePrompt) throws IOException {
    _LOG.info("Prompt: {}", prompt);
    _LOG.info("Negative prompt: {}", negativePrompt);

    // spring-38
    // Call Stable Diffusion XL and write the image file
    byte[] image = stableDiffusionService.generateImage(new SDPayload(prompt, negativePrompt));
    Files.write(Path.of("generated-image.jpeg"), image);
    _LOG.info("🖼️  Image generated: {}", Path.of("generated-image.jpeg"));

    return "Image generated";
  }
}
