package com.ovhcloud.ai.quarkus.chatbot.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Non-AI agent that generates the image with Stable Diffusion XL: plain Java code, no model call.
 * A non-AI agent declared as a sub-agent of a declarative agent is a static method annotated with @Agent,
 * so it cannot use @Inject: it looks up the REST client of Module 5 with CDI.current().
 * It returns the path of the image file, written in the AgenticScope for the ImageLoader agent.
 */
public class ImageGenerator {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageGenerator.class);

  // Add the static @Agent method that calls Stable Diffusion XL, writes the image file and returns its path
  // quarkus-49
}
