package com.ovhcloud.ai.quarkus.chatbot.repository;

/**
 * Score and feedback of the VisionCritic agent.
 * The VisionCritic agent returns it from the JSON answer of the vision model.
 */
public record Critique(double score, String feedback) {

}
