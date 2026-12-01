package com.ovhcloud.ai.spring.chatbot.service;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Component;

/**
 * Supplies the retrieval augmentation advisor used by the RAG chatbot.
 * The steps to build it:
 *   - load the markdown document from the classpath (src/main/resources/rag),
 *   - split it into chunks, compute their embeddings with the embedding model and store them in an in-memory vector store,
 *   - create a document retriever on this store and wrap it in a retrieval augmentation advisor.
 * The ingestion runs once, on the first question, so that starting the application calls no model.
 * see https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
 */
// spring-23
// Declare the class as a Spring component
@Component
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
      // spring-24
      // Load the document, split it and store the embeddings of each chunk
      List<Document> documents = new TextReader("classpath:rag/conference-information-talk-01.md").get();
      SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
      vectorStore.add(TokenTextSplitter.builder().build().split(documents));

      // spring-25
      // Retrieve the most relevant chunks for each question
      advisor = RetrievalAugmentationAdvisor.builder()
          .documentRetriever(VectorStoreDocumentRetriever.builder()
              .vectorStore(vectorStore)
              .topK(3)
              .similarityThreshold(0.1)
              .build())
          .build();
    }
    return advisor;
  }
}
