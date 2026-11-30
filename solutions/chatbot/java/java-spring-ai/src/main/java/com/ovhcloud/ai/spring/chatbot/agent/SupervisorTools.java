package com.ovhcloud.ai.spring.chatbot.agent;

import java.io.IOException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.ovhcloud.ai.spring.chatbot.repository.Critique;
import com.ovhcloud.ai.spring.chatbot.repository.SdxlPrompts;

/**
 * The agents of Module 7, given to the supervisor as tools: the supervisor's model decides which one to call,
 * with which arguments, from their descriptions.
 * Each tool returns short text to the model: the prompts, the path of the image, the score and the feedback.
 * The image itself never goes to the supervisor's model: the critique tool reads the file from its path.
 * see https://docs.spring.io/spring-ai/reference/api/tools.html
 */
// spring-73
// Declare the class as a Spring component
@Component
public class SupervisorTools {
  private static final Logger _LOG = LoggerFactory.getLogger(SupervisorTools.class);

  // spring-74
  // Inject the three agents of Module 7 through the constructor
  private final PromptRefiner promptRefiner;
  private final ImageGenerator imageGenerator;
  private final VisionCritic visionCritic;

  public SupervisorTools(PromptRefiner promptRefiner, ImageGenerator imageGenerator, VisionCritic visionCritic) {
    this.promptRefiner = promptRefiner;
    this.imageGenerator = imageGenerator;
    this.visionCritic = visionCritic;
  }

  // spring-75
  // Expose each agent as a tool, with a description the supervisor's model reads to choose it
  @Tool(description = "Creates or refines Stable Diffusion XL prompts from a user request and optional critic feedback")
  public SdxlPrompts refinePrompt(@ToolParam(description = "The original request of the user") String userRequest,
      @ToolParam(description = "The feedback of the previous critique") String feedback) {
    _LOG.info("🧑‍💼 Supervisor calls refinePrompt");
    return promptRefiner.refinePrompt(userRequest, feedback);
  }

  @Tool(description = "Creates an image with Stable Diffusion XL given a prompt and a negative prompt, and returns the path of the image file")
  public String generateImage(@ToolParam(description = "Prompt that explains the image") String prompt,
      @ToolParam(description = "Negative prompt that explains what the image must not contains") String negativePrompt) throws IOException {
    _LOG.info("🧑‍💼 Supervisor calls generateImage");
    return imageGenerator.generateImage(new SdxlPrompts(prompt, negativePrompt)).toString();
  }

  @Tool(description = "Critiques the generated image against the original user request and provides a score and feedback")
  public Critique critique(@ToolParam(description = "The original request of the user") String userRequest,
      @ToolParam(description = "The path of the image file returned by generateImage") String imagePath) {
    _LOG.info("🧑‍💼 Supervisor calls critique");
    Critique critique = visionCritic.critique(userRequest, Path.of(imagePath));
    _LOG.info("🧑‍⚖️ Critic score: {}", critique.score());
    _LOG.info("📊 Feedback: {}", critique.feedback());
    return critique;
  }
}
