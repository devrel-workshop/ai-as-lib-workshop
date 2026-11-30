package com.ovhcloud.ai.spring.chatbot.agent;

import java.io.IOException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.ovhcloud.ai.spring.chatbot.repository.Critique;
import com.ovhcloud.ai.spring.chatbot.repository.SdxlPrompts;

/**
 * Agent loop: refine the prompts, generate the image, critique it, and start again
 * until the critic is satisfied or after 3 iterations.
 * Spring AI has no agent API: the loop is plain Java code that calls the agents in order,
 * the "evaluator-optimizer" pattern, see https://docs.spring.io/spring-ai/reference/api/effective-agents.html
 */
// spring-66
// Declare the class as a Spring component
@Component
public class ImageLoopAgent {
  private static final Logger _LOG = LoggerFactory.getLogger(ImageLoopAgent.class);

  // spring-67
  // Inject the three agents through the constructor
  private final PromptRefiner promptRefiner;
  private final ImageGenerator imageGenerator;
  private final VisionCritic visionCritic;

  public ImageLoopAgent(PromptRefiner promptRefiner, ImageGenerator imageGenerator, VisionCritic visionCritic) {
    this.promptRefiner = promptRefiner;
    this.imageGenerator = imageGenerator;
    this.visionCritic = visionCritic;
  }

  // spring-68
  // Run refine -> generate -> critique at most 3 times, stop when the score is at least 0.8,
  // and pass the critic's feedback to the next iteration
  public Critique generate(String userRequest) throws IOException {
    String feedback = "No previous feedback - this is the first iteration.";
    Critique critique = null;
    for (int iteration = 1; iteration <= 3; iteration++) {
      SdxlPrompts sdxlPrompts = promptRefiner.refinePrompt(userRequest, feedback);
      Path image = imageGenerator.generateImage(sdxlPrompts);
      critique = visionCritic.critique(userRequest, image);
      _LOG.info("🧑‍⚖️ Critic score: {}", critique.score());
      _LOG.info("📊 Feedback: {}", critique.feedback());
      if (critique.score() >= 0.8) {
        break;
      }
      feedback = critique.feedback();
    }
    return critique;
  }
}
