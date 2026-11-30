package com.ovhcloud.ai.quarkus.chatbot;

import com.ovhcloud.ai.quarkus.chatbot.agent.ImageSupervisor;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 * Main entry for the supervisor exercise.
 * The goal is to have an endpoint as following :
 * http://localhost:8080/chatbot/supervisor.
 * The verb to use is POST.
 * The payload is the description of the image to create.
 * The response is the supervisor's summary of the process.
 * see https://quarkus.io/guides/rest
 */
// quarkus-60
// Declare a base path for the resource. call it "chatbot"
@Path("/chatbot")
public class SupervisorResource {
  // quarkus-61
  // Inject the ImageSupervisor agent
  @Inject
  ImageSupervisor imageSupervisor;

  // quarkus-62
  // Declare a POST method with the "supervisor" path
  @Path("supervisor")
  @POST
  public String ask(String request) {
    // Call the invoke method of the ImageSupervisor agent, with the workflow as supervisor context
    return imageSupervisor.invoke(request, ImageSupervisor.WORKFLOW);
  }
}
