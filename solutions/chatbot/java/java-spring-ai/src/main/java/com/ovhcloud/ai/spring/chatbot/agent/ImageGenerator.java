package com.ovhcloud.ai.spring.chatbot.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.ovhcloud.ai.spring.chatbot.repository.SDPayload;
import com.ovhcloud.ai.spring.chatbot.repository.SdxlPrompts;
import com.ovhcloud.ai.spring.chatbot.service.StableDiffusionService;

/**
 * Non-AI agent that generates the image with Stable Diffusion XL: plain Java code, no model call.
 * It uses the HTTP service client of Module 5 and returns the path of the image file.
 */
// spring-60
// Declare the class as a Spring component
@Component
public class ImageGenerator {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenerator.class);

  // spring-61
  // Inject the Stable Diffusion XL HTTP service client through the constructor
  private final StableDiffusionService stableDiffusionService;

  public ImageGenerator(StableDiffusionService stableDiffusionService) {
    this.stableDiffusionService = stableDiffusionService;
  }

  // spring-62
  // Call Stable Diffusion XL with the prompts, write the image file and return its path
  public Path generateImage(SdxlPrompts sdxlPrompts) throws IOException {
    _LOG.info("🏞️ Generating image with prompt: {}", sdxlPrompts.prompt());
    byte[] image = stableDiffusionService.generateImage(new SDPayload(sdxlPrompts.prompt(), sdxlPrompts.negativePrompt()));
    Path imagePath = Files.write(Path.of("generated-image.jpeg"), image);
    _LOG.info("🖼️  Image generated: {}", imagePath);
    return imagePath;
  }
}
