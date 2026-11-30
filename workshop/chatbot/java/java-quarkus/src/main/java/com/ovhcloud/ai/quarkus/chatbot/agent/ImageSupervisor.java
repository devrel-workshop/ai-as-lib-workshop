package com.ovhcloud.ai.quarkus.chatbot.agent;

/**
 * Supervisor: a model decides which agent to call next, from the request, the supervisor context
 * and the results of the previous calls, until it considers the work done.
 * It reuses the agents of Module 7; Quarkus creates it from the @SupervisorAgent annotation and makes it injectable, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 */
public interface ImageSupervisor {
  // Add the supervisor context: the workflow the supervisor must follow
  // quarkus-58

  // Declare the supervisor with its sub-agents, its response strategy and its maximum number of agent calls
  // quarkus-59
}
