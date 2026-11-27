package com.ovhcloud.ai.quarkus.chatbot.agent;

import com.ovhcloud.ai.quarkus.chatbot.repository.Critique;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.langchain4j.agentic.declarative.ExitCondition;
import dev.langchain4j.agentic.declarative.LoopAgent;
import dev.langchain4j.agentic.scope.AgenticScope;
import dev.langchain4j.service.V;

/**
 * Agent loop: refine the prompts, generate the image, critique it, and start again
 * until the critic is satisfied or after 3 iterations.
 * Quarkus creates the agent from the @LoopAgent annotation and makes it injectable, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface ImageLoopAgent {
  // quarkus-53
  // Declare the loop with its sub-agents and its maximum number of iterations
  @LoopAgent(description = "Generates an image and refines it until the critic is satisfied", outputKey = "critique", maxIterations = 3,
      subAgents = { PromptRefiner.class, ImageGenerator.class, CritiqueSequence.class })
  Critique generate(@V("userRequest") String userRequest, @V("feedback") String feedback);

  // quarkus-54
  // Add the exit condition: stop when the critic's score is at least 0.8,
  // and pass the critic's feedback to the next iteration
  @ExitCondition(testExitAtLoopEnd = true)
  static boolean exit(AgenticScope scope) {
    Critique critique = (Critique) scope.readState("critique");
    if (critique == null) {
      return false;
    }
    Logger log = LoggerFactory.getLogger(ImageLoopAgent.class);
    log.info("🧑‍⚖️ Critic score: {}", critique.score());
    log.info("📊 Feedback: {}", critique.feedback());
    scope.writeState("feedback", critique.feedback());
    return critique.score() >= 0.8;
  }
}
