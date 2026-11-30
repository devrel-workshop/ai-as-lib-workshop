package com.ovhcloud.ai.quarkus.chatbot.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.service.V;

/**
 * Non-AI agent that loads the generated image for the VisionCritic agent: plain Java code, no model call.
 * The image cannot be passed to the vision model as a local path, since AI Endpoints cannot read this disk,
 * so it is read here and written in the AgenticScope as an ImageContent.
 */
public class ImageLoader {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageLoader.class);

  // quarkus-51
  // Add the static @Agent method that reads the image file and returns it as an ImageContent
  @Agent(description = "Loads the generated image so that the critic can see it", outputKey = "imageBase64")
  public static ImageContent loadImage(@V("imagePath") String imagePath) throws IOException {
    _LOG.info("📂 Loading image: {}", imagePath);
    byte[] image = Files.readAllBytes(Path.of(imagePath));
    return ImageContent.from(Base64.getEncoder().encodeToString(image), "image/jpeg");
  }
}
