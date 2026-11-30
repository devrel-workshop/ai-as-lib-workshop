package com.ovhcloud.ai.spring.chatbot.agent;

/**
 * AI agent that creates, then refines with the critic's feedback, the Stable Diffusion XL prompts.
 * An agent is a ChatClient with a single role: its system message gives the role,
 * and entity() maps the JSON answer of the model onto a record,
 * see https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html
 */
// Declare the class as a Spring component
// spring-57
public class PromptRefiner {

  // Build the ChatClient with the role of the agent as system message
  // spring-58

  // Send the user request and the feedback, and map the JSON answer onto SdxlPrompts
  // spring-59
}
