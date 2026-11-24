package com.ovhcloud.ai.quarkus.chatbot.service;

import java.util.function.Supplier;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.RetrievalAugmentor;
import jakarta.inject.Inject;

/**
 * Supplies the retrieval augmentor used by the RAG chatbot.
 * The steps to build it:
 *   - load the markdown document from the classpath (src/main/resources/rag),
 *   - split it into segments, compute their embeddings with the embedding model and store them in an in-memory embedding store,
 *   - create a content retriever on this store and wrap it in a retrieval augmentor.
 * The ingestion runs once, on the first question, so that starting the application calls no model.
 * see https://docs.quarkiverse.io/quarkus-langchain4j/dev/rag.html
 */
// Declare the class as an application-scoped bean
// quarkus-18
public class RagAugmentorSupplier implements Supplier<RetrievalAugmentor> {

  // The embedding model configured in application.properties
  @Inject
  EmbeddingModel embeddingModel;

  private RetrievalAugmentor augmentor;

  @Override
  public synchronized RetrievalAugmentor get() {
    if (augmentor == null) {
      // Load the document, split it and store the embeddings of each segment
      // quarkus-19

      // Retrieve the most relevant segments for each question
      // quarkus-20
    }
    return augmentor;
  }
}
