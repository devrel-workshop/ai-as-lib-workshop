package com.ovhcloud.ai.spring.chatbot.agent;

/**
 * Supervisor: a model decides which agent to call next, from the request, the workflow in its system message
 * and the results of the previous calls, until it considers the work done.
 * Spring AI has no agent API: the supervisor is a ChatClient whose tools are the agents of Module 7,
 * and the tool-calling loop of the ChatClient runs them, see https://docs.spring.io/spring-ai/reference/api/effective-agents.html
 */
// Declare the class as a Spring component
// spring-76
public class ImageSupervisor {

  // Build the ChatClient with the workflow as system message and the agents as tools
  // spring-77

  // Send the request and return the summary written by the supervisor's model
  // spring-78
}
