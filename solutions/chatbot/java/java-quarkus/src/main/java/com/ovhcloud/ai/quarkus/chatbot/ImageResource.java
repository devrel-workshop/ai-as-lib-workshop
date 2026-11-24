package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.service.AIImageService;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the function calling exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/image.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://quarkus.io/guides/rest
 */
// quarkus-35
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class ImageResource {
  // quarkus-36
  // Inject the AIImageService service
  @Inject
  AIImageService aiImageService;

  // quarkus-37
  // Declare a POST method with the "image" path
  @Path("image")
  @POST
  public String ask(String description) {
    // Call the generate method of the AIImageService service
    return aiImageService.generate(description);
  }
}
