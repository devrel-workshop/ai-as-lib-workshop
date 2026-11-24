package com.ovhcloud.ai.quarkus.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tool the LLM can call to generate images with Stable Diffusion XL.
 * The steps to create your image generation tool:
 *   - declare the class as a CDI bean so that the AI service can use it,
 *   - define the tool and its parameters thanks to the @Tool and @P annotations from LangChain4j
 *     (see https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html),
 *   - call Stable Diffusion XL with the REST client and write the image file.
 */
// Declare the class as an application-scoped bean
// quarkus-29
public class ImageGenTools {
    private static final Logger _LOG = LoggerFactory.getLogger(ImageGenTools.class);

    // Inject the Stable Diffusion XL REST client
    // quarkus-30

    // Define the tool using the @Tool annotation
    // quarkus-31
}
