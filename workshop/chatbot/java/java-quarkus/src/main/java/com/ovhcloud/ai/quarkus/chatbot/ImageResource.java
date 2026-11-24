package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the function calling exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/image.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the answer given by the LLM once the image is generated.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-35
public class ImageResource {
  // Inject the AIImageService service
  // quarkus-36

  // Declare a POST method with the "image" path
  // Call the generate method of the AIImageService service
  // quarkus-37
}
