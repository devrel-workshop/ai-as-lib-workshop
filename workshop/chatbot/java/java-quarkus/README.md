## ⚡️ Quarkus module for AI Endpoints workshop ⚡️

**ℹ️ All solutions to this part are in the [solutions/chatbot/java/java-quarkus](../../../../solutions/chatbot/java/java-quarkus) folder. ℹ️**

### ⚠️ Prerequisites ⚠️

If you use [Easylab CDE](https://docs.easylab.yodamad.fr/) to open this project, all prerequisites are managed for you.  
In the other case you need: 
 - Java 25 
 - [Maven 3.10.x](https://maven.apache.org/download.cgi)
 - [Quarkus CLI](https://quarkus.io/guides/cli-tooling)

> Note: This module uses these libraries to make development simpler: 
>  - [LangChain4j](https://docs.langchain4j.dev/intro/)
>  - [Quarkus LangChain4j](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html)

### 🤖 Models to use 🤖
 - the script [set-env-variables.sh](../../../../bin/set-env-variables.sh) sets the default model name in the `OVH_AI_ENDPOINTS_MODEL_NAME` environment variable, and the embedding model used by the RAG chatbot in `OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME`
 - you can try another model from the [OVHcloud AI Endpoints catalog](https://www.ovhcloud.com/en/public-cloud/ai-endpoints/catalog/)

### 📚 What you'll learn 📚

In this workshop, you'll build a complete chatbot application using **Quarkus** and **LangChain4j** with **OVHcloud AI Endpoints**. The workshop is divided into progressive modules:

1. 🤖 **Simple Chatbot** - Basic synchronous chatbot
2. 🌊 **Streaming Chatbot** - Real-time streaming responses
3. 🧠 **Memory Chatbot** - Conversational memory across requests
4. 📚 **RAG Chatbot** - Answers based on the content of a document
5. 🎨 **Function Calling** - A tool the model calls to generate images
6. 🔌 **MCP Server and Client** - Expose the image generation tool over MCP, and call it back through an MCP client
7. 🔄 **Agent Loop** - Agents that refine, generate and critique an image until it matches the request
8. 🧑‍💼 **Supervisor** - A model decides which of those agents to call, and when to stop

---

## 🚀 Getting Started 🚀

### 🔧 Step 0: Project Setup

The project is already created for you! However, if you're curious about how it was created:

```bash
quarkus create app com.ovhcloud.ai.quarkus.chatbot:java-quarkus \
                  --extension='quarkus-langchain4j-openai,rest' \
                  --no-wrapper
```

👉 The project is created in [workshop/chatbot/java/java-quarkus](./)


### ▶️ Start Quarkus Dev Mode

In a dedicated terminal, go to [workshop/chatbot/java/java-quarkus](./).

Start Quarkus in development mode and **keep it running** throughout the exercises:

```bash
./run-quarkus.sh
```

You should see:
```bash
Listening for transport dt_socket at address: 5005
__  ____  __  _____   ___  __ ____  ______ 
 --/ __ \/ / / / _ | / _ \/ //_/ / / / __/ 
 -/ /_/ / /_/ / __ |/ , _/ ,< / /_/ /\ \   
--\___\_\____/_/ |_/_/|_/_/|_|\____/___/   
2026-01-30 09:49:22,865 INFO  [io.quarkus] (Quarkus Main Thread) java-quarkus-workshop 1.0.0-SNAPSHOT on JVM (powered by Quarkus 3.40.1.2) started in 2.007s. Listening on: http://0.0.0.0:8080

2026-01-30 09:49:22,867 INFO  [io.quarkus] (Quarkus Main Thread) Profile dev activated. Live Coding activated.
2026-01-30 09:49:22,867 INFO  [io.quarkus] (Quarkus Main Thread) Installed features: [cdi, langchain4j, langchain4j-openai, qute, rest, rest-client, rest-client-jackson, smallrye-context-propagation, vertx]

--
Tests paused
Press [e] to edit command line args (currently ''), [r] to resume testing, [o] Toggle test output, [:] for the terminal, [h] for more options>
```

🎯 **Tip**: Quarkus Dev Mode provides live reload! Your changes will be automatically detected.

📖 **Learn more**: [Quarkus Dev Mode Documentation](https://quarkus.io/guides/dev-mode-differences)

### 🧪 Test the Default Endpoint

Verify the application is running:

```bash
curl --header "Content-Type: application/json" --request GET http://localhost:8080/hello
```

You should see: `Hello from Quarkus REST`

---

### 💡 Using VS Code Snippets 💡

This workshop provides **VS Code code snippets** as progressive hints to help you if you get stuck.

**How to use them:**
1. 📂 Open the file you're working on in VS Code
2. 📍 Place your cursor where you want to insert the code
3. ⌨️ Type the snippet prefix (e.g., `quarkus-01`)
4. ✅ Press `Tab` or select the snippet from the autocomplete dropdown
5. ✨ The code will be automatically inserted!

> 📌 **Note**: Snippets are provided as a **last resort** hint (Level 3).
> Try to solve each step using the documentation and key classes hints first!
> The learning experience is much better when you write the code yourself! 💪

> 📦 **Missing import?** Put the cursor on the unresolved class and press `Ctrl+.` (`Cmd+.` on macOS), then pick *Import '…'*. Picking a class from the autocomplete list also adds its import.
> The exercise files only import what they already contain (some classes only exist once you add their dependency), so expect to add imports as you write the code.

---

## 🤖 Module 1: Simple Chatbot 🤖

**Goal**: Create a basic synchronous chatbot that answers questions using AI Endpoints.

![](../../../../assets/quarkus-simple-chatbot.png)

### 🎯 Architecture Overview

```
HTTP POST /chatbot/simple
    ↓
SimpleResource (REST Controller)
    ↓
AISimpleService (AI Service)
    ↓
OVHcloud AI Endpoints (OpenAI compatible Model)
```

### 📝 Step 1.1: Configure AI Endpoints Connection

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

Configure the connection to OVHcloud AI Endpoints with OpenAI compatible model.


💡 **Hints**:
- Use environment variables: `${OVH_AI_ENDPOINTS_MODEL_URL}`, `${OVH_AI_ENDPOINTS_ACCESS_TOKEN}`, `${OVH_AI_ENDPOINTS_MODEL_NAME}`
- Set `max-completion-tokens` to 512
- Set `temperature` to 0.2 for more deterministic responses

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Quarkus LangChain4j uses **application.properties** to configure the OpenAI-compatible model connection. You set the base URL, API key, model name, and tuning parameters (max tokens, temperature, logging) as Quarkus configuration properties.

📖 **Documentation**:
- [Quarkus LangChain4j OpenAI Configuration](https://docs.quarkiverse.io/quarkus-langchain4j/dev/openai-chat-model.html)
- [LangChain4j OpenAI Integration](https://docs.langchain4j.dev/integrations/language-models/open-ai)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `quarkus.langchain4j.openai.base-url`: the AI Endpoints URL
- `quarkus.langchain4j.openai.api-key`: the access token
- `quarkus.langchain4j.openai.chat-model.model-name`: the model name
- `quarkus.langchain4j.openai.chat-model.max-completion-tokens`: max completion tokens (512)
- `quarkus.langchain4j.openai.chat-model.temperature`: temperature (0.2)
- `quarkus.langchain4j.openai.log-requests` / `log-responses`: logging flags
- `quarkus.langchain4j.openai.timeout`: timeout in seconds

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-01` in your editor and press **Tab** to insert the full configuration block.

</details>

---

### 📝 Step 1.2: Create the AI Service Interface

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AISimpleService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AISimpleService.java)

Create an AI Service that will handle the communication with the LLM:

💡 **Key Concepts**:
- `@RegisterAiService`: Automatically creates an implementation that interacts with the LLM
- `@SystemMessage`: Sets the AI's role and behavior
- `@UserMessage`: Templates the user's prompt with parameters

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

In Quarkus LangChain4j, you define an **interface** annotated with `@RegisterAiService`. Quarkus automatically generates the implementation that connects to the LLM. You use `@SystemMessage` to set the AI's personality and `@UserMessage` to template the user's prompt.

📖 **Documentation**:
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)
- [LangChain4j AI Services](https://docs.langchain4j.dev/tutorials/ai-services)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- Annotate the interface with `@RegisterAiService`
- Add `@SystemMessage("You are a virtual assistant and your name is Nestor.")` on the method
- Add `@UserMessage("Answer as best possible to the following question: {question}...")` on the method
- The method signature: `String askAQuestion(String question)`, returns a `String` (synchronous)

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-02` in your editor and press **Tab** to insert the class annotation, then type `quarkus-03` and press **Tab** to insert the method with system and user message annotations.

</details>

---

### 📝 Step 1.3: Create the REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/SimpleResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/SimpleResource.java)

Create a REST endpoint that exposes the chatbot:

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/simple`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

In Quarkus, you expose HTTP endpoints using **Jakarta REST** (formerly JAX-RS) annotations on a resource class. You annotate the class with `@Path` to define the base URL, inject your AI service with `@Inject`, and create a method annotated with `@POST` and a sub-path to handle incoming requests.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)
- [Jakarta REST Annotations](https://jakarta.ee/specifications/restful-ws/3.1/jakarta-restful-ws-spec-3.1.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: sets the base path
- `@Inject AISimpleService aiEndpointService`: injects the AI service
- `@Path("simple")` + `@POST` on the method: defines a `POST /chatbot/simple` endpoint
- Method signature: `public String ask(String question)`: takes the question as the request body, returns the AI response as a `String`
- Inside the method, call `aiEndpointService.askAQuestion(question)` and return the result

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-04` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-05` for the service injection, and `quarkus-06` for the POST endpoint method.

</details>

---

### 🧪 Step 1.4: Test Your Simple Chatbot

Run the test script:

```bash
./curl-simple-chatbot.sh
```
You should see:
```bash
💬: Can you tell me what OVHcloud is and what kind of products it offers?
🤖: 
**Hello! I’m Nestor, your virtual assistant.**  
Below is a concise overview of **OVHcloud** and the range of products and services it provides.

---

## What is OVHcloud?

OVHcloud is a **global cloud computing provider** founded in France in 1999. It operates one of the world’s largest networks of data centers, with facilities across Europe, North America, Asia‑Pacific, and Africa. The company focuses on delivering **high‑performance, secure, and cost‑effective infrastructure** for businesses of all sizes—from startups to large enterprises.
```

Or manually:

```bash
curl -X POST http://localhost:8080/chatbot/simple \
  -H "Content-Type: text/plain" \
  -d "What is the capital of France?"
```

✅ **Expected**: You should receive a complete answer from the AI assistant named Nestor.
❌ **Common Issues**: If you see nothing, check the parameters (model name or max tokens for example 😇)

---

## 🌊 Module 2: Streaming Chatbot 🌊

**Goal**: Create a chatbot that streams responses in real-time using reactive programming.

![](../../../../assets/quarkus-streaming-chatbot.png)

### 🎯 Why Streaming?

Streaming responses provide:
- ⚡️ Better user experience (users see responses appear word-by-word)
- 🚀 Lower perceived latency
- 📱 Better for long responses

### 📝 Step 2.1: Create the Streaming AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIStreamingService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIStreamingService.java)

Create a service similar to `AISimpleService`, but with streaming support.

💡 **Key Change**: `Multi<String>` instead of `String` enables reactive streaming!

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `AISimpleService`, but the return type changes to enable **streaming**. In Quarkus LangChain4j, you use SmallRye Mutiny's `Multi<String>` as the return type instead of `String`. The framework automatically streams the LLM response token-by-token.

📖 **Documentation**:
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)
- [Quarkus Reactive Programming](https://quarkus.io/guides/getting-started-reactive)
- [SmallRye Mutiny - Multi](https://smallrye.io/smallrye-mutiny/latest/)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- Same `@RegisterAiService` interface annotation as `AISimpleService`
- Same `@SystemMessage` and `@UserMessage` annotations on the method
- **Key difference**: the method returns `Multi<String>` instead of `String`
- Method signature: `Multi<String> askAQuestion(String question)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-07` in your editor and press **Tab** to insert the class annotation, then `quarkus-08` for the streaming method with system and user message annotations.

</details>

---

### 📝 Step 2.2: Create the Streaming REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/StreamingResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/StreamingResource.java)

Create a streaming endpoint

💡 **Magic**: Quarkus automatically handles the streaming when you return `Multi<String>`!

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `SimpleResource`, but the endpoint returns a **reactive stream** instead of a plain string. In Quarkus REST, when you return `Multi<String>` from your endpoint method, the framework automatically streams the response to the client: no extra configuration needed.

📖 **Documentation**:
- [Quarkus REST Streaming](https://quarkus.io/guides/rest#streaming-support)
- [Quarkus REST Guide](https://quarkus.io/guides/rest)

</details>

<details>
<summary>🧩 Hint 2  —  Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path as `SimpleResource`
- `@Inject AIStreamingService streamingService`: injects the streaming AI service
- `@Path("streaming")` + `@POST` on the method: defines a `POST /chatbot/streaming` endpoint
- Method signature: `public Multi<String> ask(String question)`: returns `Multi<String>` instead of `String`
- Inside the method, call `streamingService.askAQuestion(question)` and return the `Multi<String>` result directly

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-09` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-10` for the service injection, and `quarkus-11` for the streaming POST endpoint method.

</details>

---

### 🧪 Step 2.3: Test Your Streaming Chatbot

Run the test script:

```bash
./curl-streaming-chatbot.sh
```
You should see:
```bash
: Can you tell me what OVHcloud is and what kind of products it offers?
🤖: 
Absolutely! I’d be happy to give you a quick rundown of OVHcloud and the range of products it offers.

---

## What is OVHcloud?

OVHcloud is a global cloud computing provider headquartered in France. Founded in 1999, it has grown into one of the largest European hosting and cloud companies, operating more than 30 data centers across 7 continents. OVHcloud’s mission is to make the cloud accessible, secure, and affordable for businesses of all sizes—from startups to large enterprises.
```

Or manually:

```bash
curl -X POST http://localhost:8080/chatbot/streaming \
  -H "Content-Type: text/plain" \
  -d "Tell me a story about a cat"
```

✅ **Expected**: You should see the response appear progressively, word by word!

---

## 🧠 Module 3: Memory Chatbot 🧠

**Goal**: Create a chatbot that remembers previous messages in a conversation.

![](../../../../assets/quarkus-memory-chatbot.png)

### 🎯 Why Memory?

Memory allows:
- 💬 Multi-turn conversations
- 🔄 Context retention across requests
- 👤 Personalized interactions per user

### 📝 Step 3.1: Create the Memory AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIMemoryService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIMemoryService.java)

Create a service with memory support.

💡 **Key Concepts**:
- `@ApplicationScoped`: Bean lives for the application lifetime
- `@MemoryId`: Associates conversations with specific users/sessions

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

To add memory to an AI service in Quarkus LangChain4j, you need two things: make the bean **application-scoped** (so it lives for the entire application lifetime and retains state), and use a **memory ID** parameter to associate conversations with specific users or sessions.

📖 **Documentation**:
- [Quarkus LangChain4j Memory](https://docs.quarkiverse.io/quarkus-langchain4j/dev/messages-and-memory.html)
- [LangChain4j Chat Memory](https://docs.langchain4j.dev/tutorials/chat-memory/)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@ApplicationScoped` on the interface: keeps the bean alive for the entire application (required for memory)
- `@RegisterAiService` on the interface: same as before
- Same `@SystemMessage` and `@UserMessage` on the method
- **Key difference**: add a `@MemoryId String memoryId` parameter to the method: this identifies which conversation/user the memory belongs to
- Method signature: `Multi<String> askAQuestion(String question, @MemoryId String memoryId)`: streaming with memory

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-12` in your editor and press **Tab** to insert the class-level annotations (`@ApplicationScoped` + `@RegisterAiService`), then `quarkus-13` for the method with memory support.

</details>

---

### 📝 Step 3.2: Create the Memory REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/MemoryResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/MemoryResource.java)

Create an endpoint with memory.

💡 **Production Tip**: Replace `"user-one"` with actual user identifiers from authentication!

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `StreamingResource`: a REST endpoint returning `Multi<String>`. The key difference is that you inject `AIMemoryService` instead, and when calling its method you pass a **memory ID** string to identify the user/session.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)
- [Quarkus LangChain4j Memory](https://docs.quarkiverse.io/quarkus-langchain4j/dev/messages-and-memory.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject AIMemoryService aiMemoryService`: injects the memory-aware AI service
- `@Path("memory")` + `@POST` on the method: defines a `POST /chatbot/memory` endpoint
- Method signature: `public Multi<String> ask(String question)`: returns a streaming response
- Inside the method, call `aiMemoryService.askAQuestion(question, "user-one")`: pass a hardcoded memory ID for now

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-14` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-15` for the service injection, and `quarkus-16` for the POST endpoint method with memory ID.

</details>

---

### 🧪 Step 3.3: Test Your Memory Chatbot

Run the test script multiple times to see memory in action:

```bash
./curl-memory-chatbot.sh
```
You should see:
```bash
💬: My name is Stéphane
🤖: 
Hello Stéphane! 👋  
It’s great to meet you. How can I assist you today?

Press any key to continue

💬: Do you remember my name?
🤖: 
Hello Stéphane! 👋  
Yes, I remember your name—nice to see you again. How can I assist you today?
```

Or manually:

```bash
# First conversation
curl -X POST http://localhost:8080/chatbot/memory \
  -H "Content-Type: text/plain" \
  -d "My name is Alice and I live in Paris"

# Second conversation (AI remembers!)
curl -X POST http://localhost:8080/chatbot/memory \
  -H "Content-Type: text/plain" \
  -d "Where do I live?"
```

✅ **Expected**: The AI remembers information from previous messages!

---

## 📚 Module 4: RAG Chatbot 📚

**Goal**: Create a chatbot that answers questions using the content of a document (Retrieval Augmented Generation).

![](../../../../assets/quarkus-rag-chatbot.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant RagResource
    participant AIRagService
    participant RagAugmentorSupplier
    participant Embedding Store
    participant AI Endpoints

    Note over User,AI Endpoints: 📥 Ingestion Phase (first question only)
    User->>RagResource: POST /chatbot/rag "What is SnowCamp 2027 program?"
    RagResource->>AIRagService: askAQuestion(question)
    AIRagService->>RagAugmentorSupplier: get()
    RagAugmentorSupplier->>RagAugmentorSupplier: Load document, split into segments
    RagAugmentorSupplier->>AI Endpoints: Embed segments (embedding model)
    RagAugmentorSupplier->>Embedding Store: Store segments with embeddings
    RagAugmentorSupplier-->>AIRagService: RetrievalAugmentor

    Note over User,AI Endpoints: 🔍 Retrieval & Generation Phase (every question)
    AIRagService->>AI Endpoints: Embed the question (embedding model)
    AIRagService->>Embedding Store: Semantic search
    Embedding Store-->>AIRagService: Top 3 relevant segments
    AIRagService->>AI Endpoints: question + segments (LLM)
    AI Endpoints-->>AIRagService: Response tokens
    AIRagService-->>RagResource: Stream of tokens (Multi)
    RagResource-->>User: Streamed answer based on the document

    Note over AIRagService,AI Endpoints: Context from the document<br/>reduces hallucinations
```

### 🎯 Why RAG?

RAG allows:
- 📄 Answers based on your own documents, not only on what the model learned
- 🎯 Up-to-date and precise facts (here: the program of a conference)
- 🔍 Only the relevant parts of the document are sent to the model

The document to index is already in the project: [src/main/resources/rag/conference-information-talk-01.md](src/main/resources/rag/conference-information-talk-01.md).

### 📝 Step 4.1: Configure the Embedding Model

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

First, **delete the `quarkus.langchain4j.openai.chat-model.max-completion-tokens` line** of Step 1.1. From this module on, the answers draw on a whole document, and later on the agents answer with JSON documents. With a reasoning model such as `gpt-oss-120b`, the limit also covers the reasoning tokens: 512 tokens cut the answer before its end.

Then add the embedding model.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

To search a document by meaning, each part of it is turned into a vector by an **embedding model**. OVHcloud AI Endpoints exposes embedding models with the same OpenAI-compatible API as the chat model, so the `quarkus-langchain4j-openai` extension already provides an `EmbeddingModel` bean: you only need to tell it which model to use. It shares the base URL and the API key you configured in Module 1.

📖 **Documentation**:
- [Quarkus LangChain4j OpenAI Embedding Models](https://docs.quarkiverse.io/quarkus-langchain4j/dev/openai-embedding-model.html)
- [LangChain4j Embedding Models](https://docs.langchain4j.dev/tutorials/rag#embedding-model)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `quarkus.langchain4j.openai.embedding-model.model-name`: the embedding model to use
- Use the `${OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME}` environment variable for the value (`bge-m3` by default)

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-17` in your editor and press **Tab** to insert the embedding model configuration. The snippet does not delete the `max-completion-tokens` line: delete it by hand.

</details>

---

### 📝 Step 4.2: Create the Retrieval Augmentor

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/RagAugmentorSupplier.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/RagAugmentorSupplier.java)

Index the document and create the component that adds its relevant parts to each question.

💡 **Key Concepts**:
- **Ingestion**: load the document, split it into segments, store the embedding of each segment
- **Retrieval**: find the segments closest to the question and add them to the prompt

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An AI service gets document content through a **retrieval augmentor**. You provide it with a class implementing `Supplier<RetrievalAugmentor>` (already declared in the file): Quarkus calls it when it creates the AI service. In the `get()` method, you build it once:
1. **Ingest** the document: load it from the classpath, split it into segments, and store the embedding of each segment in an in-memory embedding store.
2. **Retrieve**: create a content retriever on this store, and wrap it in a retrieval augmentor.

Building it in `get()` rather than at startup means the application starts without calling any model: the document is indexed on the first question.

📖 **Documentation**:
- [Quarkus LangChain4j RAG](https://docs.quarkiverse.io/quarkus-langchain4j/dev/rag.html)
- [LangChain4j RAG](https://docs.langchain4j.dev/tutorials/rag)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@ApplicationScoped` on the class: Quarkus needs it as a bean to inject the `EmbeddingModel`
- The class already implements `Supplier<RetrievalAugmentor>`, injects the embedding model of Step 4.1, and its `get()` method builds the augmentor once (`synchronized`, kept in the `augmentor` field): you write the two parts of `get()`
- `ClassPathDocumentLoader.loadDocument("rag/conference-information-talk-01.md", new TextDocumentParser())`: loads the document
- `EmbeddingStoreIngestor.builder()` with `.documentSplitter(DocumentSplitters.recursive(8000, 50))`, `.embeddingModel(...)`, `.embeddingStore(new InMemoryEmbeddingStore<>())`, then `.build().ingest(document)`
- `EmbeddingStoreContentRetriever.builder()` with the same store and model, `.maxResults(3)` and `.minScore(0.1)`
- `DefaultRetrievalAugmentor.builder().contentRetriever(...).build()`: assign it to the `augmentor` field

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-18` in your editor and press **Tab** to insert the class annotation, then, in `get()`, `quarkus-19` for the ingestion and `quarkus-20` for the retrieval augmentor.

</details>

---

### 📝 Step 4.3: Create the RAG AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIRagService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIRagService.java)

Create an AI service that uses your retrieval augmentor.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is the streaming AI service of Module 2, with one more attribute on `@RegisterAiService`: the retrieval augmentor supplier to use. Only this service uses it: the chatbots of the previous modules keep answering without the document.

📖 **Documentation**:
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)
- [Quarkus LangChain4j RAG](https://docs.quarkiverse.io/quarkus-langchain4j/dev/rag.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RegisterAiService(retrievalAugmentor = RagAugmentorSupplier.class)` on the interface
- Same `@SystemMessage` and `@UserMessage` as in Module 2
- Method signature: `Multi<String> askAQuestion(String question)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-21` in your editor and press **Tab** to insert the class annotation, then `quarkus-22` for the streaming method.

</details>

---

### 📝 Step 4.4: Create the RAG REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/RagResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/RagResource.java)

Create the endpoint of the RAG chatbot.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is the streaming resource of Module 2, with one difference: a method returning `Multi` runs on the **event loop**, where blocking calls are forbidden. The first question indexes the document, which is a blocking call to the embedding model, so the method must run on a **worker thread**.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)
- [Quarkus REST execution model](https://quarkus.io/guides/rest#execution-model-blocking-non-blocking)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject AIRagService aiRagService`: injects the RAG AI service
- `@Path("rag")` + `@POST` on the method: defines a `POST /chatbot/rag` endpoint
- `@Blocking` (from `io.smallrye.common.annotation`) on the method: runs it on a worker thread
- Method signature: `public Multi<String> ask(String question)`, which calls `aiRagService.askAQuestion(question)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-23` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-24` for the service injection, and `quarkus-25` for the POST endpoint method.

</details>

---

### 🧪 Step 4.5: Test Your RAG Chatbot

Run the test script:

```bash
./curl-rag-chatbot.sh
```
You should see:
```bash
💬: What is SnowCamp 2027 program?
🤖: 
Hello! I’m Nestor, your virtual assistant. Here’s a quick rundown of the SnowCamp 2027 program:
...
🎓 Lab – 2 hours
- When: Thursday, January 14, 2027 – 13:45 to 15:45
- Speakers: Matthieu Vincent (Sopra Steria) and Stéphane Philippart (OVHcloud)
...
```

Or manually:

```bash
curl -N -X POST http://localhost:8080/chatbot/rag \
  -H "Content-Type: text/plain" \
  -d "Who are the speakers of the lab at SnowCamp 2027?"
```

✅ **Expected**: The answer quotes facts from the document (date, subject, speakers). Ask the same question to `/chatbot/simple`: without the document, the model can only guess.

❌ **Common Issues**: The first question takes a few more seconds: it indexes the document. An answer that stops in the middle means the `max-completion-tokens` line is still there (Step 4.1). An error mentioning the embedding model means `OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME` is not set (run the application with `./run-quarkus.sh`).

---

## 🎨 Module 5: Function Calling with Image Generation 🎨

**Goal**: Create a tool that the AI can call to perform an action - here, generating an image with Stable Diffusion XL.

![](../../../../assets/quarkus-function-calling-chatbot.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant ImageResource
    participant AIImageService
    participant AI Endpoints LLM
    participant ImageGenTools
    participant SDXL API

    User->>ImageResource: POST /chatbot/image "A cat wizard"
    ImageResource->>AIImageService: generate(description)
    AIImageService->>AI Endpoints LLM: Prompt + tools list
    AI Endpoints LLM-->>AIImageService: Tool call: generateImage(prompt, negativePrompt)
    AIImageService->>ImageGenTools: generateImage(prompt, negativePrompt)
    ImageGenTools->>SDXL API: REST client call with prompts
    SDXL API-->>ImageGenTools: Image bytes
    ImageGenTools->>ImageGenTools: Write generated-image.jpeg
    ImageGenTools-->>AIImageService: "Image generated"
    AIImageService->>AI Endpoints LLM: Prompt + tool result
    AI Endpoints LLM-->>AIImageService: Final answer
    AIImageService-->>ImageResource: Answer
    ImageResource-->>User: Answer

    Note over AI Endpoints LLM,ImageGenTools: The model decides autonomously<br/>when to call the tool
```

### 🎯 What is Function Calling?

Function calling (Tools) allows the AI to:
- 🔧 Execute real-world actions
- 🌐 Access external APIs
- 🤖 Decide when and how to use tools

In this module, you'll call Stable Diffusion XL with a REST client, and expose it as a tool the model can call.

### 📝 Step 5.1: Configure Stable Diffusion REST Client

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

In Quarkus, REST clients are configured via **application.properties**. You need to set the base URL for the Stable Diffusion REST client interface using the Quarkus REST Client configuration key pattern.

📖 **Documentation**:
- [Quarkus REST Client Configuration](https://quarkus.io/guides/rest-client#configuring-the-client)
- [OVH AI Endpoints - Stable Diffusion XL](https://www.ovhcloud.com/en/public-cloud/ai-endpoints/catalog/stable-diffusion-xl/)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `quarkus.rest-client."<fully-qualified-interface-name>".url`: sets the base URL for the REST client
- The fully qualified name is `com.ovhcloud.ai.quarkus.chatbot.service.StableDiffusionService`
- Use the `${OVH_AI_ENDPOINTS_SD_URL}` environment variable for the URL value

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-26` in your editor and press **Tab** to insert the REST client URL configuration.

</details>

---

### 📝 Step 5.2: Create the Stable Diffusion Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/StableDiffusionService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/StableDiffusionService.java)

Create a REST client to call the Stable Diffusion XL API.

💡 **Note**: The payload structure is already defined in [SDPayload.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/repository/SDPayload.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

You need to create a **MicroProfile REST Client** interface that calls the Stable Diffusion XL API. In Quarkus, you annotate an interface with `@RegisterRestClient` and the framework generates the HTTP client implementation. You also use `@ClientHeaderParam` to set headers like `Content-Type` and `Authorization`.

📖 **Documentation**:
- [Quarkus REST Client](https://quarkus.io/guides/rest-client)
- [MicroProfile REST Client](https://download.eclipse.org/microprofile/microprofile-rest-client-3.0/microprofile-rest-client-spec-3.0.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RegisterRestClient` on the interface: registers it as a REST client
- `@ClientHeaderParam(name = "Content-Type", value = "application/json")` on the interface: sets the content type header
- `@POST` on the method: the Stable Diffusion API is called with a POST request
- `@ClientHeaderParam(name = "Authorization", value = "Bearer ${quarkus.langchain4j.openai.api-key}")` on the method: sets the auth header using the existing API key config
- Method signature: `byte[] generateImage(SDPayload payload)`: takes an `SDPayload` and returns raw image bytes

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-27` in your editor and press **Tab** to insert the interface declaration with `@RegisterRestClient`, then `quarkus-28` for the POST method with authorization header.

</details>

---

### 📝 Step 5.3: Create the Image Generation Tool

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/ImageGenTools.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/ImageGenTools.java)

Create a tool that the AI service can call.

💡 **Key Concepts**:
- `@Tool`: Describes a method the model can ask to call
- `@P`: Describes each parameter, so the model knows what to send

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A **tool** is a method of a CDI bean annotated with LangChain4j's `@Tool`. Its description and the descriptions of its parameters (`@P`) are sent to the model with the prompt; when the model decides to call the tool, Quarkus LangChain4j invokes the method with the arguments the model chose and sends the result back to the model. Here the method calls Stable Diffusion XL with the REST client of Step 5.2 and writes the image to a file.

📖 **Documentation**:
- [Quarkus LangChain4j Function Calling](https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html)
- [LangChain4j Tools](https://docs.langchain4j.dev/tutorials/tools)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@ApplicationScoped` on the class: the tool must be a CDI bean
- `@RestClient StableDiffusionService stableDiffusionService`: injects the REST client of Step 5.2
- `@Tool("Tool to create an image with Stable Diffusion XL given a prompt and a negative prompt.")` (`dev.langchain4j.agent.tool.Tool`) on a public `generateImage` method
- `@P(description = "Prompt that explains the image") String prompt` and `@P(description = "Negative prompt that explains what the image must not contains") String negativePrompt`: the parameters. Use the `description` attribute rather than the `@P("...")` shorthand: in Module 6, the MCP server reads the shorthand as the parameter *name*
- Inside the method: call `stableDiffusionService.generateImage(new SDPayload(prompt, negativePrompt))`, write the bytes with `Files.write(Path.of("generated-image.jpeg"), image)`, and return a short text for the model, such as `"Image generated"`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-29` in your editor and press **Tab** to insert the class annotation, then `quarkus-30` for the REST client injection, `quarkus-31` for the `@Tool` method, and `quarkus-32` for the method body that calls Stable Diffusion and writes the image file.

</details>

---

### 📝 Step 5.4: Create the Image AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIImageService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIImageService.java)

Create an AI service that can use the tool.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An AI service gets tools through the `tools` attribute of `@RegisterAiService`: only this service can call them. The system message explains the job to the model: optimize the user's description into a Stable Diffusion XL prompt, create a negative prompt, and call the tool with both.

📖 **Documentation**:
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)
- [Quarkus LangChain4j Function Calling](https://docs.quarkiverse.io/quarkus-langchain4j/dev/function-calling.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RegisterAiService(tools = ImageGenTools.class)` on the interface
- `@SystemMessage`: you are an expert of Stable Diffusion XL, use the `generateImage` function with an optimized prompt and a negative prompt
- `@UserMessage("Create an image with stable diffusion XL following this description: {description}")`
- Method signature: `String generate(String description)`: a synchronous answer, sent once the tool has run

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-33` in your editor and press **Tab** to insert the class annotation, then `quarkus-34` for the method with its prompts.

</details>

---

### 📝 Step 5.5: Create the Image REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/ImageResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/ImageResource.java)

Create the endpoint that asks for an image.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is the synchronous resource of Module 1: a method returning a `String` runs on a worker thread, which is what a tool doing blocking HTTP calls needs.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject AIImageService aiImageService`: injects the image AI service
- `@Path("image")` + `@POST` on the method: defines a `POST /chatbot/image` endpoint
- Method signature: `public String ask(String description)`, which calls `aiImageService.generate(description)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-35` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-36` for the service injection, and `quarkus-37` for the POST endpoint method.

</details>

---

### 🧪 Step 5.6: Test Your Image Generation Chatbot

Run the test script:

```bash
./curl-image-chatbot.sh
```
You should see:
```bash
💬: A cat wearing a wizard hat, in a library
🤖: 
Here is the generated image of a cat wearing a wizard hat, sitting among towering bookshelves in a cozy library.
🖼️  See the generated-image.jpeg file
```

Or manually:

```bash
curl -X POST http://localhost:8080/chatbot/image \
  -H "Content-Type: text/plain" \
  -d "A red bicycle on a beach at sunset"
```

✅ **Expected**:
- The application logs show the prompt and the negative prompt the model created
- The file `generated-image.jpeg` is created (or replaced) in the project folder

❌ **Common Issues**: No image but an answer anyway? The model answered without calling the tool: check the `tools` attribute of `@RegisterAiService`, and make the description more explicit.

---

## 🔌 Module 6: MCP Server and Client with Image Generation 🔌

**Goal**: Turn the application into a Model Context Protocol (MCP) server that exposes the image generation tool of Module 5, then call that tool back through an MCP client.

![](../../../../assets/quarkus-mcp-chatbot.png)

### 🎯 What is MCP?

The Model Context Protocol allows AI models to:
- 🔧 Use external tools
- 🌐 Access real-time data
- 🤝 Interact with services

In this module, you'll expose the image generation tool of Module 5 via MCP, so that any MCP client can call it! Then you'll write such a client in the same application: an AI service that gets its tools from the MCP server instead of a Java class.

💡 **Key Concept**: the Quarkus MCP server publishes the methods annotated with LangChain4j's `@Tool` as MCP tools. The `generateImage` tool of Module 5 becomes an MCP tool as soon as the extension is added: there is no code to write.

### 📝 Step 6.1: Add MCP Extension

**File to edit**: [pom.xml](pom.xml)

💡 **Hint**: 
- Add this in the `<dependencies>` section.
- You can use also the `quarkus` CLI `quarkus ext add io.quarkiverse.mcp:quarkus-mcp-server-http`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

To expose tools via the **Model Context Protocol**, you need to add the Quarkus MCP Server extension to your project. This extension turns your Quarkus application into an MCP server that AI agents can connect to over Streamable HTTP.

📖 **Documentation**:
- [Quarkus MCP Server Guide](https://docs.quarkiverse.io/quarkus-mcp-server/dev/)
- [Model Context Protocol Specification](https://modelcontextprotocol.io/)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- Add a Maven dependency in the `<dependencies>` section of `pom.xml`:
  - Group ID: `io.quarkiverse.mcp`
  - Artifact ID: `quarkus-mcp-server-http`
- Alternatively, use the CLI: `quarkus ext add io.quarkiverse.mcp:quarkus-mcp-server-http`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-38` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 🧪 Step 6.2: Test Your MCP Server

1. **Start the Quarkus application** (if not already running):
   ```bash
   ./run-quarkus.sh
   ```

2. **Test the MCP** (the MCP server is automatically exposed):
    - go to the URL displayed when running the `./run-quarkus.sh` in the section `Extensions` and check the available tools in the `MCP Server - HTTP/SSE section`: you should see `generateImage`, the tool of Module 5
      - for more information regarding Dev UI, check [official documentation](https://quarkus.io/guides/dev-ui)
3. **Connect an MCP client** to use the tool:
   
   In the [java-langchain4j](../java-langchain4j) folder, there's an `ImageGenerationMCPChatbot.java` that can connect to your MCP server!

   See Module 6 in the [Java LangChain4J module](../java-langchain4j/README.md).


   ```bash
   cd ../java-langchain4j && ./run-jbang.sh ImageGenerationMCPChatbot.java
   ```

4. **Try it out**:
   ```
   User: Generate an image of a cat wearing a hat
   ```

✅ **Expected**: 
- The AI agent will call your tool through MCP
- An image will be generated
- The file `generated-image.jpeg` will be created

📖 **Documentation**: 
- [Quarkus MCP Server Guide](https://docs.quarkiverse.io/quarkus-mcp-server/dev/)

---

### 🔌 MCP Client: call the tool through the protocol

The Quarkus application becomes its own MCP client: a new AI service gets the `generateImage` tool from the MCP server, and no longer from the `ImageGenTools` class like in Module 5. The MCP server is the one of Step 6.1, in the same application, so nothing else needs to run; the same client could reach any other MCP server by changing its URL.

![](../../../../assets/quarkus-mcp-client-chatbot.png)

```mermaid
sequenceDiagram
    participant User
    participant McpResource
    participant AIMcpService
    participant MCP Client
    participant AI Endpoints LLM
    participant MCP Server
    participant ImageGenTools
    participant SDXL API

    User->>McpResource: POST /chatbot/mcp "A fox reading a map"
    McpResource->>AIMcpService: generate(description)
    AIMcpService->>MCP Client: List the tools
    MCP Client->>MCP Server: tools/list (Streamable HTTP, /mcp/)
    MCP Server-->>MCP Client: generateImage
    AIMcpService->>AI Endpoints LLM: Prompt + tools list
    AI Endpoints LLM-->>AIMcpService: Tool call: generateImage(prompt, negativePrompt)
    AIMcpService->>MCP Client: Execute the tool
    MCP Client->>MCP Server: tools/call generateImage
    MCP Server->>ImageGenTools: generateImage(prompt, negativePrompt)
    ImageGenTools->>SDXL API: REST client call with prompts
    SDXL API-->>ImageGenTools: Image bytes
    ImageGenTools->>ImageGenTools: Write generated-image.jpeg
    ImageGenTools-->>MCP Server: "Image generated"
    MCP Server-->>MCP Client: Tool result
    MCP Client-->>AIMcpService: Tool result
    AIMcpService->>AI Endpoints LLM: Prompt + tool result
    AI Endpoints LLM-->>AIMcpService: Final answer
    AIMcpService-->>McpResource: Answer
    McpResource-->>User: Answer

    Note over MCP Client,MCP Server: The AI service only knows the MCP client:<br/>the tool could live in any other application
```

### 📝 Step 6.3: Add MCP Client Extension

**File to edit**: [pom.xml](pom.xml)

💡 **Hint**: 
- Add this in the `<dependencies>` section.
- You can use also the `quarkus` CLI `quarkus ext add io.quarkiverse.langchain4j:quarkus-langchain4j-mcp`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The MCP client is another Quarkus LangChain4j extension. It creates the MCP clients declared in the configuration and gives their tools to the AI services that ask for them.

📖 **Documentation**:
- [Quarkus LangChain4j MCP](https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- Add a Maven dependency in the `<dependencies>` section of `pom.xml`:
  - Group ID: `io.quarkiverse.langchain4j`
  - Artifact ID: `quarkus-langchain4j-mcp`
- No version: the Quarkus platform BOM manages it, like `quarkus-langchain4j-openai`
- Alternatively, use the CLI: `quarkus ext add io.quarkiverse.langchain4j:quarkus-langchain4j-mcp`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-39` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 6.4: Configure the MCP Client

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Each MCP client is declared in `application.properties` under a name of your choice, here `image`: its transport and the URL of the MCP server. The MCP server of Step 6.1 speaks Streamable HTTP on the `/mcp/` path of this same application. The client connects on the first question that needs its tools, not at startup.

📖 **Documentation**:
- [Quarkus LangChain4j MCP — configuration](https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `quarkus.langchain4j.mcp.image.transport-type=streamable-http`
- `quarkus.langchain4j.mcp.image.url=http://localhost:${quarkus.http.port}/mcp/`: the application's own HTTP port, so it also works when you change it
- `quarkus.langchain4j.mcp.image.log-requests=true` and `log-responses=true`: show the MCP exchanges (`tools/list`, `tools/call`) in the console. They only carry local JSON-RPC, no credential

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-40` in your editor and press **Tab** to insert the MCP client configuration.

</details>

---

### 📝 Step 6.5: Create the MCP AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIMcpService.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/service/AIMcpService.java)

Create an AI service that gets its tools from the MCP client.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is the AI service of Step 5.4, with one difference: instead of `tools = ImageGenTools.class`, the method asks for the tools of an MCP client with `@McpToolBox`. An AI service without `@McpToolBox` gets no MCP tool, so the other chatbots of the application are unchanged.

📖 **Documentation**:
- [Quarkus LangChain4j MCP](https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html)
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RegisterAiService` on the interface, with no `tools` attribute
- `@SystemMessage` and `@UserMessage`: the same prompts as in Step 5.4
- `@McpToolBox("image")` (`io.quarkiverse.langchain4j.mcp.runtime.McpToolBox`) on the method: the name of the MCP client of Step 6.4
- Method signature: `String generate(String description)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-41` in your editor and press **Tab** to insert the class annotation, then `quarkus-42` for the method with its prompts and `@McpToolBox`.

</details>

---

### 📝 Step 6.6: Create the MCP REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/McpResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/McpResource.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The same synchronous resource as in Step 5.5, on another path.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject AIMcpService aiMcpService`: injects the MCP AI service
- `@Path("mcp")` + `@POST` on the method: defines a `POST /chatbot/mcp` endpoint
- Method signature: `public String ask(String description)`, which calls `aiMcpService.generate(description)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-43` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-44` for the service injection, and `quarkus-45` for the POST endpoint method.

</details>

---

### 🧪 Step 6.7: Test Your MCP Client

Run the test script:

```bash
./curl-mcp-chatbot.sh
```
You should see:
```bash
💬: A fox reading a map, in a misty forest
🤖: 
The image of a fox reading a map in a misty forest has been generated.
🖼️  See the generated-image.jpeg file
```

✅ **Expected**:
- The console shows the MCP exchanges: a `tools/list` request answered with `generateImage`, then a `tools/call` request with the prompt and the negative prompt the model created
- The file `generated-image.jpeg` is created (or replaced) in the project folder

❌ **Common Issues**: No image but an answer anyway? The model answered without calling the tool: check `@McpToolBox("image")` and that its name matches the `quarkus.langchain4j.mcp.image.*` properties.

📖 **Documentation**: 
- [Quarkus LangChain4j MCP](https://docs.quarkiverse.io/quarkus-langchain4j/dev/mcp.html)

---

## 🔄 Module 7: Agent Loop with Image Generation 🔄

**Goal**: Build an image generator made of agents that cooperate in a loop: one writes the Stable Diffusion XL prompts, one generates the image, and a sequence of two loads the image and scores it. The loop stops when the critic is satisfied.

![](../../../../assets/quarkus-image-generator-agent.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant AgentResource
    participant ImageLoopAgent
    participant PromptRefiner
    participant ImageGenerator
    participant CritiqueSequence as critique (sequence)
    participant ImageLoader
    participant VisionCritic
    participant AI Endpoints LLM
    participant Vision Model
    participant SDXL API

    User->>AgentResource: POST /chatbot/agent "A lighthouse in a storm"
    AgentResource->>ImageLoopAgent: generate(userRequest, feedback)

    Note over ImageLoopAgent: Iteration 1

    ImageLoopAgent->>PromptRefiner: refinePrompt(userRequest, feedback)
    PromptRefiner->>AI Endpoints LLM: Generate optimized SDXL prompts
    AI Endpoints LLM-->>PromptRefiner: SdxlPrompts (prompt + negativePrompt)
    PromptRefiner-->>ImageLoopAgent: scope["sdxlPrompts"]

    ImageLoopAgent->>ImageGenerator: generateImage(sdxlPrompts)
    ImageGenerator->>SDXL API: REST client call with prompts
    SDXL API-->>ImageGenerator: Image bytes
    ImageGenerator-->>ImageLoopAgent: scope["imagePath"] (generated-image.jpeg)

    ImageLoopAgent->>CritiqueSequence: critique()
    CritiqueSequence->>ImageLoader: loadImage(imagePath)
    ImageLoader-->>CritiqueSequence: scope["imageBase64"] (ImageContent)
    CritiqueSequence->>VisionCritic: critique(userRequest, imageBase64)
    VisionCritic->>Vision Model: Evaluate image vs request
    Vision Model-->>VisionCritic: Critique (score + feedback)
    VisionCritic-->>CritiqueSequence: scope["critique"]
    CritiqueSequence-->>ImageLoopAgent: Critique

    ImageLoopAgent->>ImageLoopAgent: @ExitCondition: score >= 0.8?

    alt score < 0.8 and iterations < maxIterations
        Note over ImageLoopAgent: Loop again with the critic's feedback
        ImageLoopAgent->>PromptRefiner: refinePrompt(userRequest, critique.feedback)
        ImageLoopAgent->>ImageGenerator: generateImage(sdxlPrompts)
        ImageLoopAgent->>CritiqueSequence: critique()
    end

    ImageLoopAgent-->>AgentResource: Critique (last score + feedback)
    AgentResource-->>User: "Final score: ..."

    Note over PromptRefiner,VisionCritic: Refine → Generate → Critique → Repeat
```

### 🎯 What is an Agent Loop?

An **agent** is an AI service method annotated with `@Agent`: the annotation gives it a description and an `outputKey`, the name under which its result is written in the **AgenticScope**, the state shared by the agents. The `@V` annotations of an agent's parameters read their values from that state, so the agents never call each other: they read what the previous one wrote.

A **loop agent** runs its sub-agents in order, again and again, until an exit condition is met or a maximum number of iterations is reached:

1. 🧠 **PromptRefiner** (AI agent, default model): creates the Stable Diffusion XL prompts from the user request and the critic's feedback
2. 🎨 **ImageGenerator** (non-AI agent, plain Java): calls Stable Diffusion XL with the REST client of Module 5 and returns the path of the image file
3. 🔍 **critique** (sequence agent): runs two agents, once and in order
   - 📂 **ImageLoader** (non-AI agent, plain Java): loads the image file for the critic
   - 👁️ **VisionCritic** (AI agent, vision model): looks at the image and returns a score and a feedback

A **sequence agent** runs its sub-agents once, in order, and returns the output of the last one. The critic needs the image itself, as an `ImageContent`: AI Endpoints cannot read a file on your machine, so a path is not enough. Loading it is the job of the ImageLoader, which keeps each agent to a single role: the ImageGenerator creates the image, the ImageLoader reads it, the VisionCritic judges it. The image travels from one to the other through the AgenticScope, and the sequence returns only the critique. Module 8 relies on that: a supervisor reads what each agent returns, and a path is much shorter than an image.

The agents exchange two records, already written for you in the `repository` package next to `SDPayload`: [SdxlPrompts](src/main/java/com/ovhcloud/ai/quarkus/chatbot/repository/SdxlPrompts.java) (`prompt`, `negativePrompt`) and [Critique](src/main/java/com/ovhcloud/ai/quarkus/chatbot/repository/Critique.java) (`score`, `feedback`). An agent that returns a record gets the JSON answer of the model mapped onto it, which is why the system messages ask for that exact JSON shape.

This is the agent of Module 7 of the [Java LangChain4j module](../java-langchain4j/README.md), written the Quarkus way: with Quarkus LangChain4j, the agents and the loop are **declared with annotations** (`@LoopAgent`, `@SequenceAgent`, `@ExitCondition`) instead of being assembled with `AgenticServices` builders, and Quarkus makes the loop an injectable bean.

> **Note**: the `quarkus-langchain4j-agentic` extension is in **preview**: its API may still change.

### 📝 Step 7.1: Add the Agentic Extension

**File to edit**: [pom.xml](pom.xml)

💡 **Hint**: 
- Add this in the `<dependencies>` section.
- You can use also the `quarkus` CLI `quarkus ext add io.quarkiverse.langchain4j:quarkus-langchain4j-agentic`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The agents come from the LangChain4j agentic module; the Quarkus LangChain4j agentic extension builds them at build time from their annotations and exposes them as CDI beans.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [LangChain4j Agents](https://docs.langchain4j.dev/tutorials/agents)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- Add a Maven dependency in the `<dependencies>` section of `pom.xml`:
  - Group ID: `io.quarkiverse.langchain4j`
  - Artifact ID: `quarkus-langchain4j-agentic`
- No version: the Quarkus platform BOM manages it

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-46` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 7.2: Configure the Vision Model

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The critic must see the image, so it needs a vision model, whereas the other agents use the default model of Step 1.1. Quarkus LangChain4j supports several **named models**: each one is configured under its own name, here `vision`, and an AI service selects it with `@ModelName`. The vision model is served by AI Endpoints with the same OpenAI-compatible API, the same URL and the same token; only the model name changes, read from the `OVH_AI_ENDPOINTS_VLLM_MODEL` environment variable.

📖 **Documentation**:
- [Quarkus LangChain4j — configuring several models](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html#_configuring_the_chat_model)
- [Quarkus LangChain4j OpenAI](https://docs.quarkiverse.io/quarkus-langchain4j/dev/openai-chat-model.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `quarkus.langchain4j.vision.chat-model.provider=openai`: the `vision` model uses the OpenAI provider
- `quarkus.langchain4j.openai.vision.base-url` and `quarkus.langchain4j.openai.vision.api-key`: the same values as the default model
- `quarkus.langchain4j.openai.vision.chat-model.model-name=${OVH_AI_ENDPOINTS_VLLM_MODEL}`
- `quarkus.langchain4j.openai.vision.timeout=300` and `quarkus.langchain4j.openai.vision.chat-model.temperature=0.0`
- `quarkus.langchain4j.openai.vision.log-requests=false` and `log-responses=false`: the requests carry the whole image, encoded in base64

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-47` in your editor and press **Tab** to insert the vision model configuration.

</details>

---

### 📝 Step 7.3: Create the PromptRefiner Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/PromptRefiner.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/PromptRefiner.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An AI agent is written like an AI service: an interface method with `@SystemMessage` and `@UserMessage`. The `@Agent` annotation adds its description and its `outputKey`: the returned `SdxlPrompts` is written in the AgenticScope under `sdxlPrompts`. The `{{userRequest}}` and `{{feedback}}` placeholders, and the `@V` parameters, are read from the AgenticScope. The system message asks for a JSON answer in the exact shape of the record.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [LangChain4j Agents](https://docs.langchain4j.dev/tutorials/agents#agents-in-langchain4j)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@SystemMessage`: you are an expert prompt engineer for Stable Diffusion XL; answer with ONLY a JSON object `{"prompt": "...", "negativePrompt": "..."}`; take the critic's feedback into account
- `@UserMessage`: the user request (`{{userRequest}}`) and the previous critic feedback (`{{feedback}}`)
- `@Agent(description = "...", outputKey = "sdxlPrompts")` (`dev.langchain4j.agentic.Agent`)
- Method signature: `SdxlPrompts refinePrompt(@V("userRequest") String userRequest, @V("feedback") String feedback)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-48` in your editor and press **Tab** to insert the agent method.

</details>

---

### 📝 Step 7.4: Create the ImageGenerator Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageGenerator.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageGenerator.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Not every agent needs a model: a **non-AI agent** is plain Java code that reads and writes the AgenticScope like the others. When it is a sub-agent of a declarative agent, it is a **static** method annotated with `@Agent`. LangChain4j calls it without creating a CDI bean, so `@Inject` is not available: get the Stable Diffusion XL REST client of Module 5 with `CDI.current()`. The agent writes the image file and returns its path, written in the AgenticScope under `imagePath`: loading the image for the critic is the job of another agent (Step 7.6).

> ℹ️ The `static` method is required by quarkus-langchain4j 1.13, the version this workshop uses. The Quarkus LangChain4j documentation below describes the 2.0 line, where a non-AI agent can also be a CDI bean with an instance `@Agent` method and injected fields: that does not work in 1.13.

📖 **Documentation**:
- [LangChain4j Agents — non-AI agents](https://docs.langchain4j.dev/tutorials/agents)
- [Quarkus LangChain4j Agentic — non-AI agents (2.0 line)](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [Quarkus CDI](https://quarkus.io/guides/cdi-reference)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Agent(description = "...", outputKey = "imagePath")` on a `public static String generateImage(@V("sdxlPrompts") SdxlPrompts sdxlPrompts) throws IOException` method
- `CDI.current().select(StableDiffusionService.class, RestClient.LITERAL).get()`: the REST client, with its `@RestClient` qualifier
- `stableDiffusionService.generateImage(new SDPayload(sdxlPrompts.prompt(), sdxlPrompts.negativePrompt()))`, then `Files.write(Path.of("generated-image.jpeg"), image)`
- Return the path: `"generated-image.jpeg"`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-49` in your editor and press **Tab** to insert the agent method.

</details>

---

### 📝 Step 7.5: Create the VisionCritic Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/VisionCritic.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/VisionCritic.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The critic is an AI agent like the PromptRefiner, with two differences: it receives the image (an `ImageContent` parameter, read from the AgenticScope under `imageBase64`, where the ImageLoader of Step 7.6 writes it), and it uses the `vision` model of Step 7.2, selected with `@ModelName`.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [Quarkus LangChain4j AI Services](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@SystemMessage`: you are an expert image critic; answer with ONLY a JSON object `{"score": "", "feedback": ""}`, the score between 0.0 and 1.0
- `@UserMessage`: the original user request (`{{userRequest}}`)
- `@Agent(description = "...", outputKey = "critique")`
- `@ModelName("vision")` (`io.quarkiverse.langchain4j.ModelName`)
- Method signature: `Critique critique(@V("userRequest") String userRequest, @V("imageBase64") ImageContent imageBase64)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-50` in your editor and press **Tab** to insert the agent method.

</details>

---

### 📝 Step 7.6: Create the ImageLoader Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageLoader.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageLoader.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A second non-AI agent, written like the ImageGenerator: a static `@Agent` method. It reads the path written by the ImageGenerator under `imagePath`, loads the file and returns it as an `ImageContent`, the type the vision model reads, written in the AgenticScope under `imageBase64`. The vision model is called through AI Endpoints, which cannot read a file on your machine: the image is sent encoded in base64.

📖 **Documentation**:
- [LangChain4j Agents — non-AI agents](https://docs.langchain4j.dev/tutorials/agents#non-ai-agents)
- [LangChain4j — ImageContent](https://docs.langchain4j.dev/apidocs/dev/langchain4j/data/message/ImageContent.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Agent(description = "...", outputKey = "imageBase64")` on a `public static ImageContent loadImage(@V("imagePath") String imagePath) throws IOException` method
- `Files.readAllBytes(Path.of(imagePath))`
- `ImageContent.from(Base64.getEncoder().encodeToString(image), "image/jpeg")`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-51` in your editor and press **Tab** to insert the agent method.

</details>

---

### 📝 Step 7.7: Group the Loading and the Critique in a Sequence

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/CritiqueSequence.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/CritiqueSequence.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A **sequence agent** is an interface method annotated with `@SequenceAgent`: it runs its sub-agents once, in order, and returns the value written under its `outputKey`. Here it runs the ImageLoader then the VisionCritic, and returns the critique. Its `name` and `description` are what another agent sees of it: the loop does not need them, the supervisor of Module 8 does. The method takes no argument, since its sub-agents read what they need from the AgenticScope.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [LangChain4j Agents — sequential workflow](https://docs.langchain4j.dev/tutorials/agents#sequential-workflow)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@SequenceAgent(name = "critique", outputKey = "critique", description = "...", subAgents = { ImageLoader.class, VisionCritic.class })` (`dev.langchain4j.agentic.declarative.SequenceAgent`)
- Method signature: `Critique critique()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `quarkus-52` in your editor and press **Tab** to insert the sequence.

</details>

---

### 📝 Step 7.8: Create the Agent Loop

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageLoopAgent.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageLoopAgent.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The loop is an interface method annotated with `@LoopAgent`: it lists its sub-agents, in order, and its maximum number of iterations. Its parameters are written in the AgenticScope before the first sub-agent runs. A static method annotated with `@ExitCondition` decides, from the AgenticScope, whether to stop; with `testExitAtLoopEnd = true`, it is tested after each full iteration rather than after each sub-agent. It also copies the critic's feedback into `feedback`, which the PromptRefiner reads at the next iteration.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [LangChain4j Agents — loop](https://docs.langchain4j.dev/tutorials/agents)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@LoopAgent(description = "...", outputKey = "critique", maxIterations = 3, subAgents = { PromptRefiner.class, ImageGenerator.class, CritiqueSequence.class })`
- Method signature: `Critique generate(@V("userRequest") String userRequest, @V("feedback") String feedback)`
- `@ExitCondition(testExitAtLoopEnd = true)` on `static boolean exit(AgenticScope scope)`
- In the exit condition: `scope.readState("critique")`, `scope.writeState("feedback", critique.feedback())`, and `return critique.score() >= 0.8`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-53` in your editor and press **Tab** to insert the loop declaration, then `quarkus-54` for the exit condition.

</details>

---

### 📝 Step 7.9: Create the Agent REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/AgentResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/AgentResource.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Quarkus makes the loop agent a CDI bean: inject it and call it like any AI service. The first iteration has no feedback yet, so the resource passes a sentence saying so.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject ImageLoopAgent imageLoopAgent`: injects the loop agent
- `@Path("agent")` + `@POST` on a `public String ask(String userRequest)` method
- Call `imageLoopAgent.generate(userRequest, "No previous feedback - this is the first iteration.")` and return the final score and feedback

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-55` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-56` for the agent injection, and `quarkus-57` for the POST endpoint method.

</details>

---

### 🧪 Step 7.10: Test Your Agent Loop

Run the test script:

```bash
./curl-agent-chatbot.sh
```

The loop can take a few minutes: each iteration calls the model, Stable Diffusion XL and the vision model. Follow it in the application logs:

```bash
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
📂 Loading image: generated-image.jpeg
🧑‍⚖️ Critic score: 0.75
📊 Feedback: ...
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
📂 Loading image: generated-image.jpeg
🧑‍⚖️ Critic score: 0.85
📊 Feedback: ...
```

The answer is the last score and feedback of the critic, and `generated-image.jpeg` holds the last image.

✅ **Expected**:
- One to three iterations, each one with a new prompt built from the previous feedback
- The loop stops as soon as the score reaches 0.8, or after 3 iterations

❌ **Common Issues**:
- `No agent provides an output key named 'imageBase64'` (or `'imagePath'`) when the application starts: Quarkus checks at build time that every `@V` parameter is written by an agent of the loop. Check the `subAgents` lists of the `@LoopAgent` and of the `@SequenceAgent`, and the `outputKey` of each agent
- `No agent provides an output key named 'userRequest'` when the application starts: `ImageLoopAgent` is not injected anywhere yet, so Quarkus does not see it as the entry point that provides `userRequest`. Complete `AgentResource` (Step 7.9)
- A JSON parsing error on `SdxlPrompts` with `Unexpected end-of-input`: the JSON was cut before its end. Check that the `max-completion-tokens` line is deleted (Step 4.1)
- `Quarkus was not able to determine class '...ImageGenerator' as an AiService at build time. Consider annotating the class with '@CreatedAware'` on the first request: the `@Agent` method of `ImageGenerator` is not `static`. Without a static `@Agent` method, LangChain4j does not recognise the class as a non-AI agent and tries to build it as an AI agent; making the class a CDI bean does not help in quarkus-langchain4j 1.13 (see Step 7.4)
- An error about the `vision` model: check the `quarkus.langchain4j.openai.vision.*` properties and the `OVH_AI_ENDPOINTS_VLLM_MODEL` environment variable
- A JSON parsing error on `SdxlPrompts` or `Critique`: the model did not answer with the JSON shape asked in the system message; run it again

---

## 🧑‍💼 Module 8: Supervisor Agent with Image Generation 🧑‍💼

**Goal**: Reuse the agents of Module 7, but let a model decide which one to call next, and when the image is good enough, instead of a loop with a fixed order and a coded exit condition.

![](../../../../assets/quarkus-supervisor-image-generator-agent.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant SupervisorResource
    participant ImageSupervisor
    participant Supervisor LLM
    participant PromptRefiner
    participant ImageGenerator
    participant CritiqueSequence as critique (sequence)

    User->>SupervisorResource: POST /chatbot/supervisor "A red bicycle on a beach at sunset"
    SupervisorResource->>ImageSupervisor: invoke(request, WORKFLOW)

    loop Until the supervisor is satisfied (max 10 agent calls)
        ImageSupervisor->>Supervisor LLM: request + WORKFLOW + previous results
        Supervisor LLM-->>ImageSupervisor: next agent and its arguments

        alt refinePrompt
            ImageSupervisor->>PromptRefiner: refinePrompt(userRequest, feedback)
            PromptRefiner-->>ImageSupervisor: scope["sdxlPrompts"]
        else generateImage
            ImageSupervisor->>ImageGenerator: generateImage(sdxlPrompts)
            ImageGenerator-->>ImageSupervisor: scope["imagePath"] ("generated-image.jpeg")
        else critique
            ImageSupervisor->>CritiqueSequence: critique()
            Note over CritiqueSequence: ImageLoader, then VisionCritic (Module 7)
            CritiqueSequence-->>ImageSupervisor: scope["critique"] (score + feedback)
        else done
            Supervisor LLM-->>ImageSupervisor: done + summary of the process
        end
    end

    ImageSupervisor-->>SupervisorResource: summary (SUMMARY strategy)
    SupervisorResource-->>User: summary with the final score
```

### 🎯 What is a Supervisor Agent?

The loop of Module 7 is a **workflow**: the order of the agents and the exit condition are written in the code. A **supervisor** is an agent whose plan is made by a model: at each step, the supervisor shows its model the request, a **supervisor context** (the instructions to follow), the result of the previous call, and the list of its sub-agents with their name, description and arguments. The model answers with the next agent to call and its arguments, or `done`.

| | Module 7: `@LoopAgent` | Module 8: `@SupervisorAgent` |
|---|---|---|
| Order of the agents | Fixed, the `subAgents` order | Chosen by the model at each step |
| Stop | `@ExitCondition` or `maxIterations` | The model says `done`, or `maxAgentsInvocations` |
| Arguments of the agents | Read from the AgenticScope | Written by the model, or read from the AgenticScope |
| Answer | The `outputKey` value (`Critique`) | Here the summary the model writes when it answers `done` (`SUMMARY`) |

The supervisor reuses the agents of Module 7 unchanged: the PromptRefiner, the ImageGenerator and the `critique` sequence. This is where the design of Module 7 pays off: the supervisor sends what the last agent returned to its model, as text. The ImageGenerator returns a path and the `critique` sequence returns the critique, so the image itself stays in the AgenticScope, where the VisionCritic reads it. An agent returning the image would send it, encoded in base64, in the supervisor's prompt.

This is the agent of Module 8 of the [Java LangChain4j module](../java-langchain4j/README.md), written the Quarkus way: the supervisor is **declared with annotations** (`@SupervisorAgent`) instead of being assembled with `AgenticServices.supervisorBuilder()`, and Quarkus makes it an injectable bean.

> **Note**: a supervisor makes one model call per step on top of the agents' own calls: it is slower and costs more tokens than the loop of Module 7, and its path can change from one run to the next.

### 📝 Step 8.1: Create the Supervisor

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageSupervisor.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/agent/ImageSupervisor.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The supervisor is an interface method annotated with `@SupervisorAgent`: it lists the agents it may call, the maximum number of calls, and its **response strategy**. With `SUMMARY`, the answer is the summary of the whole process that the model writes when it decides it is done. The supervisor reads its request from the `request` key of the AgenticScope and its instructions from the `supervisorContext` key: name the method parameters after them with `@V`. The supervisor's own model is the default model.

The instructions are a text constant of the interface: the workflow to follow, step by step, with the stop rule (a score of at least 0.8, or 3 iterations). They are an instruction to a model, not code: the supervisor may still decide otherwise.

📖 **Documentation**:
- [Quarkus LangChain4j Agentic](https://docs.quarkiverse.io/quarkus-langchain4j/dev/agentic.html)
- [LangChain4j Agents — supervisor](https://docs.langchain4j.dev/tutorials/agents#supervisor-design-and-customization)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `String WORKFLOW = """..."""`: call `refinePrompt` (with "No previous feedback - this is the first iteration." as feedback), then `generateImage`, then `critique`; start again with the critic's feedback while the score is below 0.8, at most 3 times; then summarize the process with the final score
- `@SupervisorAgent(outputKey = "summary", responseStrategy = SupervisorResponseStrategy.SUMMARY, maxAgentsInvocations = 10, subAgents = { PromptRefiner.class, ImageGenerator.class, CritiqueSequence.class })`
- Method signature: `String invoke(@V("request") String request, @V("supervisorContext") String supervisorContext)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-58` in your editor and press **Tab** to insert the supervisor context, then `quarkus-59` for the supervisor declaration.

</details>

---

### 📝 Step 8.2: Create the Supervisor REST Resource

**File to edit**: [src/main/java/com/ovhcloud/ai/quarkus/chatbot/SupervisorResource.java](src/main/java/com/ovhcloud/ai/quarkus/chatbot/SupervisorResource.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Like the loop of Module 7, the supervisor is a CDI bean: inject it and call it with the request and the workflow.

📖 **Documentation**:
- [Quarkus REST Guide](https://quarkus.io/guides/rest)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Path("/chatbot")` on the class: same base path
- `@Inject ImageSupervisor imageSupervisor`: injects the supervisor
- `@Path("supervisor")` + `@POST` on a `public String ask(String request)` method
- Return `imageSupervisor.invoke(request, ImageSupervisor.WORKFLOW)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `quarkus-60` in your editor and press **Tab** to insert the class-level `@Path` annotation, then `quarkus-61` for the supervisor injection, and `quarkus-62` for the POST endpoint method.

</details>

---

### 🧪 Step 8.3: Test Your Supervisor

Run the test script:

```bash
./curl-supervisor-chatbot.sh
```

The supervisor can take a few minutes. Follow its decisions in the application logs: each `Agent Invocation` line is a choice of its model, with the arguments it wrote.

```bash
Agent Invocation: AgentInvocation{agentName='refinePrompt$0', arguments={userRequest=..., feedback=No previous feedback - this is the first iteration.}}
Agent Invocation: AgentInvocation{agentName='generateImage$1', arguments={...}}
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
Agent Invocation: AgentInvocation{agentName='critique$2', arguments={}}
📂 Loading image: generated-image.jpeg
Agent Invocation: AgentInvocation{agentName='refinePrompt$0', arguments={userRequest=..., feedback=<the critic's feedback>}}
...
Agent Invocation: AgentInvocation{agentName='done', arguments={response=...}}
```

The answer is the supervisor's summary, and `generated-image.jpeg` holds the last image.

✅ **Expected**:
- The agents are called in the order of the workflow, and `refinePrompt` receives the critic's feedback from the second iteration on
- The supervisor stops once the score reaches 0.8, or after 3 iterations, and summarizes the process with the final score

❌ **Common Issues**:
- The supervisor may call `generateImage` with an `sdxlPrompts` argument it wrote itself: this is harmless. The AgenticScope already holds the `SdxlPrompts` record written by `refinePrompt`, and the supervisor does not replace a typed value with an argument its model wrote
- The supervisor stops before the score reaches 0.8, or skips a step: its plan comes from a model, so the workflow is an instruction it may not follow exactly; make the `WORKFLOW` text more explicit, or run it again
- Fewer iterations than expected: 3 full iterations take 9 agent calls, and `maxAgentsInvocations = 10` caps them; raise it if you raise the number of iterations in the workflow

---

## 🎓 Workshop Complete! 🎓

Congratulations! You've built a complete AI-powered application with:
- ✅ Simple synchronous chatbot
- ✅ Streaming real-time responses
- ✅ Conversational memory
- ✅ RAG chatbot answering from a document
- ✅ Function calling with an image generation tool
- ✅ MCP server exposing the image generation tool
- ✅ MCP client calling that tool through the protocol
- ✅ Agent loop refining an image with a vision critic
- ✅ Supervisor agent orchestrating the same agents

### 🚀 Next Steps

Want to go further? Try:
- 🔐 Add user authentication and use real user IDs for memory
- 📊 Index several documents and store the embeddings in a persistent store (pgvector, Redis…)
- 🎨 Create additional tools (weather, database queries, etc.)
- 🌐 Deploy to production with container images

### 📚 Additional Resources

- [Quarkus Documentation](https://quarkus.io/guides/)
- [LangChain4j Documentation](https://docs.langchain4j.dev/)
- [OVHcloud AI Endpoints](https://endpoints.ai.cloud.ovh.net/)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [Quarkus LangChain4j Extension](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html)
- [Quarkus MCP Server Extension](https://docs.quarkiverse.io/quarkus-mcp-server/dev/)

### 💬 Need Help?

- Check the solutions in [solutions/chatbot/java/java-quarkus](../../../../solutions/chatbot/java/java-quarkus)
- Ask the workshop facilitator
- Consult the documentation links provided throughout

---

**Happy coding! ⚡️🤖**
