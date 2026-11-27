package com.ovhcloud.ai.quarkus.chatbot;

/**
 * Main entry for the supervisor exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/supervisor.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the supervisor's summary of the process.
 * see https://quarkus.io/guides/rest
 */
// Declare a base path for the resource. call it "chatbot"
// quarkus-60
public class SupervisorResource {
  // Inject the ImageSupervisor agent
  // quarkus-61

  // Declare a POST method with the "supervisor" path
  // Call the invoke method of the ImageSupervisor agent, with the workflow as supervisor context
  // quarkus-62
}
