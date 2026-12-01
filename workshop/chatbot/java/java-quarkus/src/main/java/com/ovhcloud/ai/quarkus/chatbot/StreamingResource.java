package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the streaming chatbot exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/streaming.
 * The verb to use is POST.
 * The payload is the question to send to the LLM.
 * The response is the answer given by the LLM.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-09
public class StreamingResource {
  // Inject the AIStreamingService service
  // quarkus-10

  // Declare a POST method with the "streaming" path and activate the streaming
  // mode
  // Call the askAQuestion method of the AIStreamingService service and stream the
  // answer, see https://quarkus.io/guides/getting-started-reactive
  // quarkus-11
  
}
