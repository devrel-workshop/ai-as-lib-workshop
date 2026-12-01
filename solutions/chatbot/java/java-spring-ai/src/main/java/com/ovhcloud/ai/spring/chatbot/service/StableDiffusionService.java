package com.ovhcloud.ai.spring.chatbot.service;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

import com.ovhcloud.ai.spring.chatbot.repository.SDPayload;

/**
 * Service to call Stable Diffusion XL model for image generation.
 * See https://endpoints.ai.cloud.ovh.net/models/stable-diffusion-xl for more details.
 * Use an HTTP service interface: Spring creates the client from the annotations,
 * see https://docs.spring.io/spring-framework/reference/integration/rest-clients.html#rest-http-interface
 * Its URL and its Authorization header come from the "sdxl" group in application.properties.
 */
public interface StableDiffusionService {
  // spring-33
  // Declare a POST exchange that sends the payload as JSON and returns the image bytes
  @PostExchange(contentType = "application/json")
  byte[] generateImage(@RequestBody SDPayload payload);
}
