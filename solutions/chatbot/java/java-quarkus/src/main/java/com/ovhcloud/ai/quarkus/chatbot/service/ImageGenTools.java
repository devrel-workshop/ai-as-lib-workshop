package com.ovhcloud.ai.quarkus.chatbot.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ovhcloud.ai.quarkus.chatbot.repository.SDPayload;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Tool the LLM can call to generate images with Stable Diffusion XL.
 * The steps to create your image generation tool:
 *   - declare the class as a CDI bean so that the AI service can use it,
 *   - define the tool and its parameters thanks to the @Tool and @P annotations from LangChain4j
 *     (see https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html),
 *   - call Stable Diffusion XL with the REST client and write the image file.
 */
// quarkus-29
// Declare the class as an application-scoped bean
@ApplicationScoped
public class ImageGenTools {
    private static final Logger _LOG = LoggerFactory.getLogger(ImageGenTools.class);

    // quarkus-30
    // Inject the Stable Diffusion XL REST client
    @RestClient
    StableDiffusionService stableDiffusionService;

    // quarkus-31
    // Define the tool using the @Tool annotation
    @Tool("Tool to create an image with Stable Diffusion XL given a prompt and a negative prompt.")
    public String generateImage(@P(description = "Prompt that explains the image") String prompt, @P(description = "Negative prompt that explains what the image must not contains") String negativePrompt) throws IOException {
        _LOG.info("Prompt: {}", prompt);
        _LOG.info("Negative prompt: {}", negativePrompt);

        // quarkus-32
        byte[] image = stableDiffusionService.generateImage(new SDPayload(prompt, negativePrompt));

        Files.write(Path.of("generated-image.jpeg"), image);
        _LOG.info(String.format("🖼️  Image generated: %s", Path.of("generated-image.jpeg")));

        return "Image generated";
    }
}
