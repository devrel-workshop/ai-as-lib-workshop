package com.ovhcloud.ai.quarkus.chatbot.agent;

/**
 * Critiquing an image is two steps: load the image file, then ask the vision model to judge it.
 * The sequence runs them in order; the image travels between them through the AgenticScope,
 * and the sequence returns only the critique.
 * see https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface CritiqueSequence {
  // Declare a sequence named "critique" that runs ImageLoader then VisionCritic
  // quarkus-52
}
