package com.ovhcloud.ai.quarkus.chatbot.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Non-AI agent that generates the image with Stable Diffusion XL: plain Java code, no model call.
 * A non-AI agent declared as a sub-agent of a declarative agent is a static method annotated with @Agent,
 * so it cannot use @Inject: it looks up the REST client of Module 5 with CDI.current().
 * It returns the image as an ImageContent, written in the AgenticScope for the VisionCritic agent.
 */
public class ImageGenerator {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenerator.class);

  // Add the static @Agent method that calls Stable Diffusion XL, writes the image file and returns it as an ImageContent
  // quarkus-49
}
