package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the agent loop exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/agent.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the last score and feedback of the critic.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-53
public class AgentResource {
  // Inject the ImageLoopAgent agent
  // quarkus-54

  // Declare a POST method with the "agent" path
  // Call the generate method of the ImageLoopAgent agent, with no feedback for the first iteration
  // quarkus-55
}
