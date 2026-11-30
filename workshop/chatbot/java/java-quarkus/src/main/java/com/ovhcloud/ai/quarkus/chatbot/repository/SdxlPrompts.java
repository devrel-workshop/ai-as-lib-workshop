package com.ovhcloud.ai.quarkus.chatbot.repository;

/**
 * Prompts for Stable Diffusion XL, created by the PromptRefiner agent and read by the ImageGenerator agent.
 * The PromptRefiner agent returns it from the JSON answer of the model.
 */
public record SdxlPrompts(String prompt, String negativePrompt) {

}
