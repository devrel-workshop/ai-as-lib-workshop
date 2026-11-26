package com.ovhcloud.ai.quarkus.chatbot.agent;

/**
 * AI agent that creates, then refines with the critic's feedback, the Stable Diffusion XL prompts.
 * An agent is an AI service method annotated with @Agent: its outputKey is the name under which
 * its result is written in the AgenticScope, the state shared by the agents, see
 * https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html
 * The @V annotations read the method parameters from that shared state.
 */
public interface PromptRefiner {
  // Add the @SystemMessage, @UserMessage and @Agent annotations and the refinePrompt method
  // quarkus-48
}
