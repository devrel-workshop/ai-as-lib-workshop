package com.ovhcloud.ai.quarkus.chatbot.agent;

/**
 * Agent loop: refine the prompts, generate the image, critique it, and start again
 * until the critic is satisfied or after 3 iterations.
 * Quarkus creates the agent from the @LoopAgent annotation and makes it injectable, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface ImageLoopAgent {
  // Declare the loop with its sub-agents and its maximum number of iterations
  // quarkus-53

  // Add the exit condition: stop when the critic's score is at least 0.8,
  // and pass the critic's feedback to the next iteration
  // quarkus-54
}
