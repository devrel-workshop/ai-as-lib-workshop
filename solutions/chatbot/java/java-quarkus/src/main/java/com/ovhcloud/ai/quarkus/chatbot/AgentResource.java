package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.agent.ImageLoopAgent;
import com.ovhcloud.ai.quarkus.chatbot.repository.Critique;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the agent loop exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/agent.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the last score and feedback of the critic.
 * see https://quarkus.io/guides/rest
 */
// quarkus-55
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class AgentResource {
  // quarkus-56
  // Inject the ImageLoopAgent agent
  @Inject
  ImageLoopAgent imageLoopAgent;

  // quarkus-57
  // Declare a POST method with the "agent" path
  @Path("agent")
  @POST
  public String ask(String userRequest) {
    // Call the generate method of the ImageLoopAgent agent, with no feedback for the first iteration
    Critique critique = imageLoopAgent.generate(userRequest, "No previous feedback - this is the first iteration.");
    return "Final score: %s - %s".formatted(critique.score(), critique.feedback());
  }
}
