package com.ovhcloud.ai.spring.chatbot.service;

import java.util.function.Supplier;

import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.embedding.EmbeddingModel;

/**
 * Supplies the retrieval augmentation advisor used by the RAG chatbot.
 * The steps to build it:
 *   - load the markdown document from the classpath (src/main/resources/rag),
 *   - split it into chunks, compute their embeddings with the embedding model and store them in an in-memory vector store,
 *   - create a document retriever on this store and wrap it in a retrieval augmentation advisor.
 * The ingestion runs once, on the first question, so that starting the application calls no model.
 * see https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
 */
// Declare the class as a Spring component
// spring-23
public class RagAdvisorSupplier implements Supplier<Advisor> {

  // The embedding model configured in application.properties
  private final EmbeddingModel embeddingModel;

  private Advisor advisor;

  public RagAdvisorSupplier(EmbeddingModel embeddingModel) {
    this.embeddingModel = embeddingModel;
  }

  @Override
  public synchronized Advisor get() {
    if (advisor == null) {
      // Load the document, split it and store the embeddings of each chunk
      // spring-24

      // Retrieve the most relevant chunks for each question
      // spring-25
    }
    return advisor;
  }
}
