package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the RAG chatbot exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/rag.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM, based on the indexed document.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-23
public class RagResource {
  // Inject the AIRagService service
  // quarkus-24

  // Declare a POST method with the "rag" path and activate the streaming mode.
  // Run it on a worker thread: the first call indexes the document,
  // which is a blocking call to the embedding model.
  // Call the askAQuestion method of the AIRagService service and stream the answer
  // quarkus-25
}
