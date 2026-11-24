package com.ovhcloud.ai.quarkus.chatbot.service;

import java.util.function.Supplier;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.enterprise.context.ApplicationScoped;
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
// quarkus-18
// Declare the class as an application-scoped bean
@ApplicationScoped
public class RagAugmentorSupplier implements Supplier<RetrievalAugmentor> {

  // The embedding model configured in application.properties
  @Inject
  EmbeddingModel embeddingModel;

  private RetrievalAugmentor augmentor;

  @Override
  public synchronized RetrievalAugmentor get() {
    if (augmentor == null) {
      // quarkus-19
      // Load the document, split it and store the embeddings of each segment
      Document document = ClassPathDocumentLoader.loadDocument("rag/conference-information-talk-01.md", new TextDocumentParser());
      InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
      EmbeddingStoreIngestor.builder()
          .documentSplitter(DocumentSplitters.recursive(8000, 50))
          .embeddingModel(embeddingModel)
          .embeddingStore(embeddingStore)
          .build()
          .ingest(document);

      // quarkus-20
      // Retrieve the most relevant segments for each question
      augmentor = DefaultRetrievalAugmentor.builder()
          .contentRetriever(EmbeddingStoreContentRetriever.builder()
              .embeddingStore(embeddingStore)
              .embeddingModel(embeddingModel)
              .maxResults(3)
              .minScore(0.1)
              .build())
          .build();
    }
    return augmentor;
  }
}
