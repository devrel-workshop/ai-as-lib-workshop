package com.ovhcloud.ai.quarkus.chatbot.agent;

import dev.langchain4j.agentic.declarative.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.service.V;

/**
 * Supervisor: a model decides which agent to call next, from the request, the supervisor context
 * and the results of the previous calls, until it considers the work done.
 * It reuses the agents of Module 7; Quarkus creates it from the @SupervisorAgent annotation and makes it injectable, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface ImageSupervisor {
  // quarkus-58
  // Add the supervisor context: the workflow the supervisor must follow
  String WORKFLOW = """
      You are an image generation supervisor. Your goal is to produce the best possible image matching the user's request.
      Follow this workflow:
      1. First, call refinePrompt to create optimized SDXL prompts from the user's request. Use "No previous feedback - this is the first iteration." as initial feedback.
      2. Then, call generateImage (no argument needed) to generate the image.
      3. Then, call critique to evaluate how well the image matches the user's request.
      4. If the critic's score is below 0.8, call refinePrompt again incorporating the critic's feedback, then call generateImage again, then critique again.
      5. Repeat until the critic's score is >= 0.8 or you have completed 3 full iterations (refine + generate + critique).
      6. When satisfied or after 3 iterations, stop and provide a summary of the process including the final score.
      """;

  // quarkus-59
  // Declare the supervisor with its sub-agents, its response strategy and its maximum number of agent calls
  @SupervisorAgent(outputKey = "summary", responseStrategy = SupervisorResponseStrategy.SUMMARY, maxAgentsInvocations = 10,
      subAgents = { PromptRefiner.class, ImageGenerator.class, CritiqueSequence.class })
  String invoke(@V("request") String request, @V("supervisorContext") String supervisorContext);
}
