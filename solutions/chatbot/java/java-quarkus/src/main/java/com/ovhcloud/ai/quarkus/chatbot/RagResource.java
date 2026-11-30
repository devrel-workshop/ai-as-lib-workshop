package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.service.AIRagService;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the RAG chatbot exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/rag.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, based on the indexed document.
 * see https://quarkus.io/guides/rest
 */
// quarkus-23
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class RagResource {
  // quarkus-24
  // Inject the AIRagService service
  @Inject
  AIRagService aiRagService;

  // quarkus-25
  // Declare a POST method with the "rag" path and activate the streaming mode.
  // @Blocking runs it on a worker thread: the first call indexes the document,
  // which is a blocking call to the embedding model.
  @Path("rag")
  @POST
  @Blocking
  public Multi<String> ask(String question) {
    // Call the askAQuestion method of the AIRagService service and stream the answer
    return aiRagService.askAQuestion(question);
  }
}
