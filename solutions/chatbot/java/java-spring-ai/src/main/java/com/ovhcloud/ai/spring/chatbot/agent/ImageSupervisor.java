package com.ovhcloud.ai.spring.chatbot.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Supervisor: a model decides which agent to call next, from the request, the workflow in its system message
 * and the results of the previous calls, until it considers the work done.
 * Spring AI has no agent API: the supervisor is a ChatClient whose tools are the agents of Module 7,
 * and the tool-calling loop of the ChatClient runs them, see https://docs.spring.io/spring-ai/reference/api/effective-agents.html
 */
// spring-76
// Declare the class as a Spring component
@Component
public class ImageSupervisor {

  // spring-77
  // Build the ChatClient with the workflow as system message and the agents as tools
  private final ChatClient chatClient;

  public ImageSupervisor(ChatClient.Builder chatClientBuilder, SupervisorTools supervisorTools) {
    this.chatClient = chatClientBuilder
        .defaultSystem("""
            You are an image generation supervisor. Your goal is to produce the best possible image matching the user's request.
            Follow this workflow:
            1. First, call refinePrompt to create optimized SDXL prompts from the user's request. Use "No previous feedback - this is the first iteration." as initial feedback.
            2. Then, call generateImage with the prompt and the negative prompt returned by refinePrompt.
            3. Then, call critique with the user's request and the image path returned by generateImage.
            4. If the critic's score is below 0.8, call refinePrompt again incorporating the critic's feedback, then call generateImage again, then critique again.
            5. Repeat until the critic's score is >= 0.8 or you have completed 3 full iterations (refine + generate + critique).
            6. When satisfied or after 3 iterations, stop and provide a summary of the process including the final score.
            """)
        .defaultTools(supervisorTools)
        .build();
  }

  // spring-78
  // Send the request and return the summary written by the supervisor's model
  public String invoke(String request) {
    return chatClient.prompt()
        .user(request)
        .call()
        .content();
  }
}
