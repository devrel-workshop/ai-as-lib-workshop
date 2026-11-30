package com.ovhcloud.ai.quarkus.chatbot.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Non-AI agent that loads the generated image for the VisionCritic agent: plain Java code, no model call.
 * The image cannot be passed to the vision model as a local path, since AI Endpoints cannot read this disk,
 * so it is read here and written in the AgenticScope as an ImageContent.
 */
public class ImageLoader {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageLoader.class);

  // Add the static @Agent method that reads the image file and returns it as an ImageContent
  // quarkus-51
}
