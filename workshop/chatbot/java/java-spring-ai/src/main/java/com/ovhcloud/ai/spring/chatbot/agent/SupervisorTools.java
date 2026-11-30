package com.ovhcloud.ai.spring.chatbot.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The agents of Module 7, given to the supervisor as tools: the supervisor's model decides which one to call,
 * with which arguments, from their descriptions.
 * Each tool returns short text to the model: the prompts, the path of the image, the score and the feedback.
 * The image itself never goes to the supervisor's model: the critique tool reads the file from its path.
 * see https://docs.spring.io/spring-ai/reference/api/tools.html
 */
// Declare the class as a Spring component
// spring-73
public class SupervisorTools {
  private static final Logger _LOG = LoggerFactory.getLogger(SupervisorTools.class);

  // Inject the three agents of Module 7 through the constructor
  // spring-74

  // Expose each agent as a tool, with a description the supervisor's model reads to choose it
  // spring-75
}
