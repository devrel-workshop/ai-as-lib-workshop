package com.ovhcloud.ai.quarkus.chatbot.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ovhcloud.ai.quarkus.chatbot.repository.SDPayload;
import com.ovhcloud.ai.quarkus.chatbot.repository.SdxlPrompts;
import com.ovhcloud.ai.quarkus.chatbot.service.StableDiffusionService;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.service.V;
import jakarta.enterprise.inject.spi.CDI;

/**
 * Non-AI agent that generates the image with Stable Diffusion XL: plain Java code, no model call.
 * A non-AI agent declared as a sub-agent of a declarative agent is a static method annotated with @Agent,
 * so it cannot use @Inject: it looks up the REST client of Module 5 with CDI.current().
 * It returns the image as an ImageContent, written in the AgenticScope for the VisionCritic agent.
 */
public class ImageGenerator {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenerator.class);

  // quarkus-49
  // Add the static @Agent method that calls Stable Diffusion XL, writes the image file and returns it as an ImageContent
  @Agent(description = "Creates an image with Stable Diffusion XL given a prompt and a negative prompt", outputKey = "imageBase64")
  public static ImageContent generateImage(@V("sdxlPrompts") SdxlPrompts sdxlPrompts) throws IOException {
    _LOG.info("🏞️ Generating image with prompt: {}", sdxlPrompts.prompt());
    StableDiffusionService stableDiffusionService = CDI.current().select(StableDiffusionService.class, RestClient.LITERAL).get();
    byte[] image = stableDiffusionService.generateImage(new SDPayload(sdxlPrompts.prompt(), sdxlPrompts.negativePrompt()));
    Files.write(Path.of("generated-image.jpeg"), image);
    _LOG.info("🖼️  Image generated: generated-image.jpeg");
    return ImageContent.from(Base64.getEncoder().encodeToString(image), "image/jpeg");
  }
}
