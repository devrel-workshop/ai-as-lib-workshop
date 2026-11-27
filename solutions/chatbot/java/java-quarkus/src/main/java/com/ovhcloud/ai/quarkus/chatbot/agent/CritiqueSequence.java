package com.ovhcloud.ai.quarkus.chatbot.agent;

import com.ovhcloud.ai.quarkus.chatbot.repository.Critique;

import dev.langchain4j.agentic.declarative.SequenceAgent;

/**
 * Critiquing an image is two steps: load the image file, then ask the vision model to judge it.
 * The sequence runs them in order; the image travels between them through the AgenticScope,
 * and the sequence returns only the critique.
 * see https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface CritiqueSequence {
  // quarkus-52
  // Declare a sequence named "critique" that runs ImageLoader then VisionCritic
  @SequenceAgent(name = "critique", outputKey = "critique", description = """
      Critiques the generated image against the original user request and provides a score and feedback.
      Takes no argument: it reads the image and the request from the shared context.
      Must be called after generateImage.""",
      subAgents = { ImageLoader.class, VisionCritic.class })
  Critique critique();
}
