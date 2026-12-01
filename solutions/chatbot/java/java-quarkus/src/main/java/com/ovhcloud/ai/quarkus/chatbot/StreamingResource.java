package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.service.AIStreamingService;

import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the streaming chatbot exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/streaming.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM.
 * see https://quarkus.io/guides/rest
 */
// quarkus-09
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class StreamingResource {
  // quarkus-10
  // Inject the AIStreamingService service
  @Inject
  AIStreamingService streamingService;

  // quarkus-11
  // Declare a POST method with the "streaming" path and activate the streaming
  // mode
  @Path("streaming")
  @POST
  public Multi<String> ask(String question) {
    // Call the askAQuestion method of the AIStreamingService service and stream the
    // answer, see https://quarkus.io/guides/getting-started-reactive
    return streamingService.askAQuestion(question);
  }
}
