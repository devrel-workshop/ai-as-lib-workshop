## 🌱 Spring AI module for AI Endpoints workshop 🌱

**ℹ️ All solutions to this part are in the [solutions/chatbot/java/java-spring-ai](../../../../solutions/chatbot/java/java-spring-ai) folder. ℹ️**

### ⚠️ Prerequisites ⚠️

If you use [Easylab CDE](https://docs.easylab.yodamad.fr/) to open this project, all prerequisites are managed for you.  
In the other case you need: 
 - Java 25 
 - [Maven 3.10.x](https://maven.apache.org/download.cgi)

> Note: This module uses these libraries to make development simpler: 
>  - [Spring Boot](https://docs.spring.io/spring-boot/index.html)
>  - [Spring AI](https://docs.spring.io/spring-ai/reference/index.html)

### 🤖 Models to use 🤖
 - the script [set-env-variables.sh](../../../../bin/set-env-variables.sh) sets the default model name in the `OVH_AI_ENDPOINTS_MODEL_NAME` environment variable, and the embedding model used by the RAG chatbot in `OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME`
 - you can try another model from the [OVHcloud AI Endpoints catalog](https://www.ovhcloud.com/en/public-cloud/ai-endpoints/catalog/)

### 📚 What you'll learn 📚

In this workshop, you'll build a complete chatbot application using **Spring Boot** and **Spring AI** with **OVHcloud AI Endpoints**. The workshop is divided into progressive modules:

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

The project is already created for you! However, if you're curious about how it was created, with [Spring Initializr](https://start.spring.io/):

```bash
curl https://start.spring.io/starter.zip \
     -d type=maven-project -d bootVersion=4.2.0 -d javaVersion=25 \
     -d groupId=com.ovhcloud.ai.spring.chatbot -d artifactId=java-spring-ai \
     -d packageName=com.ovhcloud.ai.spring.chatbot \
     -d dependencies=web,spring-ai-openai,devtools \
     -o java-spring-ai.zip
```

👉 The project is created in [workshop/chatbot/java/java-spring-ai](./)

[src/main/resources/application.properties](src/main/resources/application.properties) already turns off the OpenAI model types the workshop does not use (speech, transcription, image, moderation, decision): the OpenAI starter would otherwise create all of them at startup.

### ▶️ Start the Application

⚠️ The application starts only once the connection to AI Endpoints is configured, in [Step 1.1](#-step-11-configure-ai-endpoints-connection): the OpenAI starter needs the access token to create its chat and embedding models. Until then, it stops with `At least one credential source must be specified`. Do Step 1.1 first, then come back here.

In a dedicated terminal, go to [workshop/chatbot/java/java-spring-ai](./).

Start the application and **keep it running** throughout the exercises:

```bash
./run-spring.sh
```

You should see:
```bash
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.0)

... INFO 80416 --- [java-spring-ai] [  restartedMain] c.o.a.s.c.SpringChatbotApplication       : Starting SpringChatbotApplication using Java 25 ...
... INFO 80416 --- [java-spring-ai] [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
... INFO 80416 --- [java-spring-ai] [  restartedMain] c.o.a.s.c.SpringChatbotApplication       : Started SpringChatbotApplication in 0.844 seconds (process running for 1.054)
```

🎯 **Tip**: [Spring Boot DevTools](https://docs.spring.io/spring-boot/reference/using/devtools.html) restarts the application each time a class is recompiled, which VS Code does when you save a file. A change to `pom.xml` needs a manual restart: stop the application with `Ctrl+C` and run `./run-spring.sh` again. Do the same if a change does not seem to be taken into account.

### 🧪 Test the Default Endpoint

Verify the application is running:

```bash
curl --request GET http://localhost:8080/hello
```

You should see: `Hello from Spring Boot`

---

### 💡 Using VS Code Snippets 💡

This workshop provides **VS Code code snippets** as progressive hints to help you if you get stuck.

**How to use them:**
1. 📂 Open the file you're working on in VS Code
2. 📍 Place your cursor where you want to insert the code
3. ⌨️ Type the snippet prefix (e.g., `spring-01`)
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

![](../../../../assets/spring-simple-chatbot.png)

### 🎯 Architecture Overview

```
HTTP POST /chatbot/simple
    ↓
SimpleController (REST Controller)
    ↓
AISimpleService (Spring service with a ChatClient)
    ↓
OVHcloud AI Endpoints (OpenAI compatible Model)
```

### 📝 Step 1.1: Configure AI Endpoints Connection

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

Configure the connection to OVHcloud AI Endpoints with OpenAI compatible model, then [start the application](#️-start-the-application).

💡 **Hints**:
- Use environment variables: `${OVH_AI_ENDPOINTS_MODEL_URL}`, `${OVH_AI_ENDPOINTS_ACCESS_TOKEN}`, `${OVH_AI_ENDPOINTS_MODEL_NAME}`
- Set `max-completion-tokens` to 512
- Set `temperature` to 0.2 for more deterministic responses

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The Spring AI OpenAI starter auto-configures a `ChatModel` bean from **application.properties**: AI Endpoints exposes an OpenAI-compatible API, so the OpenAI starter works with it. The connection lives under `spring.ai.openai` and is shared by every OpenAI-compatible model of the application (chat now, embedding and vision later): the base URL, which must end with `/v1` because the OpenAI SDK appends the API path to it, the access token, and the timeout. The chat model properties live under `spring.ai.openai.chat`: model name, temperature, max tokens.

📖 **Documentation**:
- [Spring AI OpenAI Chat](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)
- [Spring Boot externalized configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.ai.openai.base-url`: the AI Endpoints URL
- `spring.ai.openai.api-key`: the access token
- `spring.ai.openai.chat.model`: the model name
- `spring.ai.openai.chat.temperature`: temperature (0.2)
- `spring.ai.openai.chat.max-completion-tokens`: max completion tokens (512)
- `spring.ai.openai.timeout`: timeout of the calls to AI Endpoints, as a duration (`60m`)

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-01` in your editor and press **Tab** to insert the full configuration block.

</details>

---

### 📝 Step 1.2: Create the AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AISimpleService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AISimpleService.java)

Create a Spring service that handles the communication with the LLM:

💡 **Key Concepts**:
- `ChatClient`: the fluent API of Spring AI to send a prompt to a chat model
- `ChatClient.Builder`: auto-configured by Spring AI, injected in your service to build a `ChatClient`
- System message: sets the AI's role and behavior; user message: the prompt, templated with parameters

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

In Spring AI, you call a model through a **`ChatClient`**. Spring AI auto-configures a `ChatClient.Builder` bound to the chat model of Step 1.1: inject it in the constructor of a `@Service` class, set a default system message, and build the client once. Each call then starts with `prompt()`, adds the user message, and ends with `call().content()` to get the answer as a `String`. The user message is a template: `{question}` is replaced by the value of the `question` parameter.

📖 **Documentation**:
- [Spring AI ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [Spring AI Prompts and templates](https://docs.spring.io/spring-ai/reference/api/prompt.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Service` on the class: Spring creates the bean and injects it where it is needed
- A `private final ChatClient chatClient` field, set in the constructor from the injected `ChatClient.Builder` with `.defaultSystem("You are a virtual assistant and your name is Nestor.")` then `.build()`
- The method signature: `public String askAQuestion(String question)`, returns a `String` (synchronous)
- Inside the method: `chatClient.prompt()`, then `.user(user -> user.text("Answer as best possible to the following question: {question}. The answer must be in a style of a virtual assistant.").param("question", question))`, then `.call().content()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-02` in your editor and press **Tab** to insert the class annotation, then `spring-03` for the `ChatClient` field and the constructor, and `spring-04` for the method that sends the question.

</details>

---

### 📝 Step 1.3: Create the REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/SimpleController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/SimpleController.java)

Create a REST endpoint that exposes the chatbot:

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/simple`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

In Spring Boot, you expose HTTP endpoints with **Spring MVC** annotations on a controller class. You annotate the class with `@RestController` and `@RequestMapping` to define the base URL, inject your AI service through the constructor, and create a method annotated with `@PostMapping` to handle incoming requests.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)
- [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class: a REST controller whose endpoints start with `/chatbot`
- A `private final AISimpleService aiSimpleService` field, set by the constructor: Spring injects the service
- `@PostMapping("simple")` on the method: defines a `POST /chatbot/simple` endpoint
- Method signature: `public String ask(@RequestBody String question)`: takes the question as the request body, returns the AI response as a `String`
- Inside the method, call `aiSimpleService.askAQuestion(question)` and return the result

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-05` in your editor and press **Tab** to insert the class annotations, then `spring-06` for the service injection, and `spring-07` for the POST endpoint method.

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
Hello! I’m Nestor, your virtual assistant. Here’s a quick overview of **OVHcloud** and the range of products and services it offers.

---

## What is OVHcloud?
...
```

Or manually:

```bash
curl -X POST http://localhost:8080/chatbot/simple \
  -H "Content-Type: text/plain" \
  -d "What is the capital of France?"
```

✅ **Expected**: You should receive an answer from the AI assistant named Nestor.
❌ **Common Issues**: If the answer stops in the middle, or if you see nothing, check the parameters (model name or max tokens for example 😇)

---

## 🌊 Module 2: Streaming Chatbot 🌊

**Goal**: Create a chatbot that streams responses in real-time using reactive programming.

![](../../../../assets/spring-streaming-chatbot.png)

### 🎯 Why Streaming?

Streaming responses provide:
- ⚡️ Better user experience (users see responses appear word-by-word)
- 🚀 Lower perceived latency
- 📱 Better for long responses

### 📝 Step 2.1: Create the Streaming AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIStreamingService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIStreamingService.java)

Create a service similar to `AISimpleService`, but with streaming support.

💡 **Key Change**: `stream()` instead of `call()`, and `Flux<String>` instead of `String`, enables reactive streaming!

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `AISimpleService`, but the call to the model changes to enable **streaming**. With a `ChatClient`, you replace `call()` by `stream()`: `stream().content()` returns a Project Reactor `Flux<String>`, which emits the answer piece by piece as the model generates it. Spring AI brings Reactor with it, there is no dependency to add.

📖 **Documentation**:
- [Spring AI ChatClient — streaming responses](https://docs.spring.io/spring-ai/reference/api/chatclient.html#_streaming_responses)
- [Project Reactor — Flux](https://projectreactor.io/docs/core/release/reference/coreFeatures/flux.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- Same `@Service` annotation and same `ChatClient` built in the constructor as `AISimpleService`
- Same user message, with the `{question}` parameter
- **Key difference**: end the call with `.stream().content()` instead of `.call().content()`
- Method signature: `public Flux<String> askAQuestion(String question)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-08` in your editor and press **Tab** to insert the class annotation, then `spring-09` for the `ChatClient` field and the constructor, and `spring-10` for the streaming method.

</details>

---

### 📝 Step 2.2: Create the Streaming REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/StreamingController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/StreamingController.java)

Create a streaming endpoint

💡 **Magic**: Spring MVC automatically streams the response when you return a `Flux<String>`!

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `SimpleController`, but the endpoint returns a **reactive stream** instead of a plain string. Spring MVC supports reactive return types: when a controller method returns a `Flux<String>`, the response is sent in chunks, each piece of the answer as soon as the model emits it. No extra configuration needed.

📖 **Documentation**:
- [Spring MVC — reactive types](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html#mvc-ann-async-reactive-types)
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class: same base path as `SimpleController`
- A `private final AIStreamingService aiStreamingService` field, set by the constructor
- `@PostMapping("streaming")` on the method: defines a `POST /chatbot/streaming` endpoint
- Method signature: `public Flux<String> ask(@RequestBody String question)`: returns `Flux<String>` instead of `String`
- Inside the method, call `aiStreamingService.askAQuestion(question)` and return the `Flux<String>` result directly

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-11` in your editor and press **Tab** to insert the class annotations, then `spring-12` for the service injection, and `spring-13` for the streaming POST endpoint method.

</details>

---

### 🧪 Step 2.3: Test Your Streaming Chatbot

Run the test script:

```bash
./curl-streaming-chatbot.sh
```
You should see:
```bash
💬: Can you tell me what OVHcloud is and what kind of products it offers?
🤖: 
Absolutely! I’d be happy to give you a quick rundown of OVHcloud and the range of products it offers.

---

## What is OVHcloud?
...
```

Or manually:

```bash
curl -N -X POST http://localhost:8080/chatbot/streaming \
  -H "Content-Type: text/plain" \
  -d "Tell me a story about a cat"
```

✅ **Expected**: You should see the response appear progressively, word by word! The first words take a few seconds: a reasoning model thinks before it answers.

---

## 🧠 Module 3: Memory Chatbot 🧠

**Goal**: Create a chatbot that remembers previous messages in a conversation.

![](../../../../assets/spring-memory-chatbot.png)

### 🎯 Why Memory?

Memory allows:
- 💬 Multi-turn conversations
- 🔄 Context retention across requests
- 👤 Personalized interactions per user

A model keeps nothing between two calls: the application has to send it the previous messages each time. Spring AI 2.1 does it with the **Session API**: a session stores the messages of a conversation, and session advisors add them to every prompt sent in that session.

### 📝 Step 3.1: Add the Session API

**File to edit**: [pom.xml](pom.xml)

The Session API is a separate module of Spring AI: add it to the dependencies of the project.

💡 **Hint**: Spring AI artifacts take their version from the Spring AI BOM already imported in the `pom.xml`, so the dependency needs no `<version>`.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The **Session API** is the conversation memory of Spring AI since 2.1: it replaces `ChatMemory` and its advisors, deprecated for removal in Spring AI 3.0. Its advisors module brings the session service, an in-memory session store, and the advisors that plug them into a `ChatClient`. Restart the application after the change: DevTools does not reload a new dependency.

📖 **Documentation**:
- [Spring AI Session API](https://docs.spring.io/spring-ai/reference/api/session.html)
- [Spring AI 2.1.0 release announcement](https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- `groupId`: `org.springframework.ai`
- `artifactId`: `spring-ai-session-advisor`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-14` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 3.2: Create the Memory AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIMemoryService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIMemoryService.java)

Create a streaming service, like `AIStreamingService`, with memory support.

💡 **Key Concepts**:
- `SessionService`: stores the sessions and their messages, here in memory (`InMemorySessionRepository`)
- `SessionAdvisors`: the advisors that read the session history before the call and save the new messages after it
- Session id: associates a conversation with a specific user

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An **advisor** intercepts every call of a `ChatClient`, before and after the model. To add memory, you build a `SessionService` backed by an in-memory store, and you register the session advisors as default advisors of the `ChatClient`. Then each call says which session it belongs to: the advisors find the session, or create it on its first use, add its previous messages to the prompt, and save the question and the answer once the model has answered, also in streaming mode. There is no default session: a call without a session id fails, so two users never share a conversation by mistake.

📖 **Documentation**:
- [Spring AI Session API](https://docs.spring.io/spring-ai/reference/api/session.html)
- [Spring AI Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Service` on the class, and a `private final ChatClient chatClient` field set in the constructor, as in `AIStreamingService`
- In the constructor, build the session service: `DefaultSessionService.builder().sessionRepository(InMemorySessionRepository.builder().build()).build()`
- Register the advisors on the builder, next to the system message: `.defaultAdvisors(SessionAdvisors.builder(sessionService).build())`
- Method signature: `public Flux<String> askAQuestion(String question, String sessionId)`
- In the call, between `.user(...)` and `.stream()`: `.advisors(SessionAdvisors.session(sessionId))`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-15` in your editor and press **Tab** to insert the class annotation, then `spring-16` for the `ChatClient` with its session advisors, and `spring-17` for the streaming method that runs in a session.

</details>

---

### 📝 Step 3.3: Create the Memory REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/MemoryController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/MemoryController.java)

Create a streaming endpoint that always talks in the same session.

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/memory`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is very similar to `StreamingController`. The only difference is the session id passed to the service: to keep it simple, every request uses the same one, `user-one`. In a real application, it would come from the authenticated user or from a conversation id sent by the client.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class
- A `private final AIMemoryService aiMemoryService` field, set by the constructor
- `@PostMapping("memory")` on the method: defines a `POST /chatbot/memory` endpoint
- Method signature: `public Flux<String> ask(@RequestBody String question)`
- Inside the method, call `aiMemoryService.askAQuestion(question, "user-one")`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-18` in your editor and press **Tab** to insert the class annotations, then `spring-19` for the service injection, and `spring-20` for the streaming POST endpoint method.

</details>

---

### 🧪 Step 3.4: Test Your Memory Chatbot

Run the test script:

```bash
./curl-memory-chatbot.sh
```
You should see:
```bash
💬: My name is Stéphane
🤖: 
Hello Stéphane! 👋  
I’m Nestor, your virtual assistant. It’s great to meet you. How can I help you today?

Press any key to continue

💬: Do you remember my name?
🤖: 
Absolutely, Stéphane! I’ve got your name right here. How can I assist you today?
```

Or manually:

```bash
# First conversation
curl -N -X POST http://localhost:8080/chatbot/memory \
  -H "Content-Type: text/plain" \
  -d "My name is Alice and I live in Paris"

# Second conversation (AI remembers!)
curl -N -X POST http://localhost:8080/chatbot/memory \
  -H "Content-Type: text/plain" \
  -d "Where do I live?"
```

✅ **Expected**: The AI remembers information from previous messages! Ask the same question to `/chatbot/streaming`: without a session, it cannot know.

❌ **Common Issues**: The sessions live in memory: a restart of the application, including a DevTools restart after a change, starts again from an empty conversation.

---

## 📚 Module 4: RAG Chatbot 📚

**Goal**: Create a chatbot that answers questions using the content of a document (Retrieval Augmented Generation).

![](../../../../assets/spring-rag-chatbot.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant RagController
    participant AIRagService
    participant RagAdvisorSupplier
    participant Vector Store
    participant AI Endpoints

    Note over User,AI Endpoints: 📥 Ingestion Phase (first question only)
    User->>RagController: POST /chatbot/rag "What is SnowCamp 2027 program?"
    RagController->>AIRagService: askAQuestion(question)
    AIRagService->>RagAdvisorSupplier: get()
    RagAdvisorSupplier->>RagAdvisorSupplier: Load document, split into chunks
    RagAdvisorSupplier->>AI Endpoints: Embed chunks (embedding model)
    RagAdvisorSupplier->>Vector Store: Store chunks with embeddings
    RagAdvisorSupplier-->>AIRagService: RetrievalAugmentationAdvisor

    Note over User,AI Endpoints: 🔍 Retrieval & Generation Phase (every question)
    AIRagService->>AI Endpoints: Embed the question (embedding model)
    AIRagService->>Vector Store: Similarity search
    Vector Store-->>AIRagService: Top 3 relevant chunks
    AIRagService->>AI Endpoints: question + chunks (LLM)
    AI Endpoints-->>AIRagService: Response tokens
    AIRagService-->>RagController: Stream of tokens (Flux)
    RagController-->>User: Streamed answer based on the document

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

First, **delete the `spring.ai.openai.chat.max-completion-tokens` line** of Step 1.1. From this module on, the answers draw on a whole document, and later on the agents answer with JSON documents. With a reasoning model such as `gpt-oss-120b`, the limit also covers the reasoning tokens: 512 tokens cut the answer before its end.

Then add the embedding model.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

To search a document by meaning, each part of it is turned into a vector by an **embedding model**. OVHcloud AI Endpoints exposes embedding models with the same OpenAI-compatible API as the chat model, so the OpenAI starter already provides an `EmbeddingModel` bean: you only need to tell it which model to use. It shares the base URL and the access token of the chat model.

📖 **Documentation**:
- [Spring AI OpenAI Embeddings](https://docs.spring.io/spring-ai/reference/api/embeddings/openai-embeddings.html)
- [Spring AI Embeddings API](https://docs.spring.io/spring-ai/reference/api/embeddings.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.ai.openai.embedding.model`: the embedding model to use
- Use the `${OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME}` environment variable for the value (`bge-m3` by default)

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-21` in your editor and press **Tab** to insert the embedding model configuration. The snippet does not delete the `max-completion-tokens` line: delete it by hand.

</details>

---

### 📝 Step 4.2: Add Spring AI RAG

**File to edit**: [pom.xml](pom.xml)

Add the Spring AI module that provides the retrieval augmentation advisor.

💡 **Hint**: the dependency needs no `<version>`: it comes from the Spring AI BOM. Restart the application after the change.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The RAG building blocks of Spring AI are a separate module: it provides the **retrieval augmentation advisor**, the document retrievers, and brings the vector store API with its in-memory implementation, `SimpleVectorStore`. The document reader and the text splitter are already part of Spring AI's core.

📖 **Documentation**:
- [Spring AI Retrieval Augmented Generation](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html)
- [Spring AI Vector Databases](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- `groupId`: `org.springframework.ai`
- `artifactId`: `spring-ai-rag`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-22` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 4.3: Create the Retrieval Augmentation Advisor

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/RagAdvisorSupplier.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/RagAdvisorSupplier.java)

Index the document and create the advisor that adds its relevant parts to each question.

💡 **Key Concepts**:
- **Ingestion**: load the document, split it into chunks, store the embedding of each chunk
- **Retrieval**: find the chunks closest to the question and add them to the prompt

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A `ChatClient` gets document content through an **advisor**, like the session advisors of Module 3: the `RetrievalAugmentationAdvisor` searches the chunks closest to the question and adds them to the prompt. You build it in a class implementing `Supplier<Advisor>` (already declared in the file). In the `get()` method, you build it once:
1. **Ingest** the document: read it from the classpath, split it into chunks, and add them to an in-memory vector store, which computes the embedding of each chunk with the embedding model.
2. **Retrieve**: create a document retriever on this store, and wrap it in a retrieval augmentation advisor.

Building it in `get()` rather than at startup means the application starts without calling any model: the document is indexed on the first question.

📖 **Documentation**:
- [Spring AI Retrieval Augmented Generation](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html)
- [Spring AI ETL Pipeline (readers and splitters)](https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class: Spring needs it as a bean to inject the `EmbeddingModel`
- The class already implements `Supplier<Advisor>`, receives the embedding model of Step 4.1 in its constructor, and its `get()` method builds the advisor once (`synchronized`, kept in the `advisor` field): you write the two parts of `get()`
- `new TextReader("classpath:rag/conference-information-talk-01.md").get()`: reads the document as a `List<Document>`
- `SimpleVectorStore.builder(embeddingModel).build()`: the in-memory vector store
- `vectorStore.add(TokenTextSplitter.builder().build().split(documents))`: splits the document into chunks and stores them with their embeddings
- `VectorStoreDocumentRetriever.builder()` with `.vectorStore(vectorStore)`, `.topK(3)` and `.similarityThreshold(0.1)`
- `RetrievalAugmentationAdvisor.builder().documentRetriever(...).build()`: assign it to the `advisor` field

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-23` in your editor and press **Tab** to insert the class annotation, then, in `get()`, `spring-24` for the ingestion and `spring-25` for the retrieval augmentation advisor.

</details>

---

### 📝 Step 4.4: Create the RAG AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIRagService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIRagService.java)

Create a streaming service, like `AIStreamingService`, that uses the advisor of Step 4.3.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is `AIStreamingService` with one more advisor on each call. The advisor is added to the call, with `.advisors(...)`, rather than to the `ChatClient` builder: its supplier builds it on the first question only, and only this chatbot uses it, so the other chatbots of the application keep answering without the document.

📖 **Documentation**:
- [Spring AI Retrieval Augmented Generation](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html)
- [Spring AI Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Service` on the class
- The constructor receives the `ChatClient.Builder` and the `RagAdvisorSupplier`: build the `ChatClient` with the system message, and keep the supplier in a field
- Method signature: `public Flux<String> askAQuestion(String question)`
- In the call, between `.user(...)` and `.stream()`: `.advisors(ragAdvisorSupplier.get())`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-26` in your editor and press **Tab** to insert the class annotation, then `spring-27` for the `ChatClient` and the supplier, and `spring-28` for the streaming method with the RAG advisor.

</details>

---

### 📝 Step 4.5: Create the RAG REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/RagController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/RagController.java)

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/rag`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Same streaming controller as `StreamingController`, with the `rag` path. The first question also indexes the document: it is a blocking call to the embedding model, which Spring MVC runs on the request thread, before the answer starts streaming.

📖 **Documentation**:
- [Spring MVC — reactive types](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-async.html#mvc-ann-async-reactive-types)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class
- A `private final AIRagService aiRagService` field, set by the constructor
- `@PostMapping("rag")` on the method: defines a `POST /chatbot/rag` endpoint
- Method signature: `public Flux<String> ask(@RequestBody String question)`, which returns `aiRagService.askAQuestion(question)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-29` in your editor and press **Tab** to insert the class annotations, then `spring-30` for the service injection, and `spring-31` for the streaming POST endpoint method.

</details>

---

### 🧪 Step 4.6: Test Your RAG Chatbot

Run the test script:

```bash
./curl-rag-chatbot.sh
```
You should see:
```bash
💬: What is SnowCamp 2027 program?
🤖: 
Sure! Here’s a quick overview of the SnowCamp 2027 program as it stands:
...
**Key session (lab)**  
- **When:** Thursday, 14 Jan 2027 – 13:45 to 15:45 (2 hours)  
- **Speakers:** Matthieu Vincent (Sopra Steria) and Stéphane Philippart (OVHcloud)  
- **Title:** *☕️ Java, la stack ultime pour faire de l'IA 🤖*  
...
```

Or manually:

```bash
curl -N -X POST http://localhost:8080/chatbot/rag \
  -H "Content-Type: text/plain" \
  -d "Who are the speakers of the lab at SnowCamp 2027?"
```

✅ **Expected**: The answer quotes facts from the document (date, subject, speakers). Ask the same question to `/chatbot/simple`: without the document, the model can only guess.

❌ **Common Issues**: The first question takes a few more seconds: it indexes the document. An answer that stops in the middle means the `max-completion-tokens` line is still there (Step 4.1). An error mentioning the embedding model means `OVH_AI_ENDPOINTS_EMBEDDING_MODEL_NAME` is not set (run the application with `./run-spring.sh`).

---

## 🎨 Module 5: Function Calling with Image Generation 🎨

**Goal**: Create a tool that the AI can call to perform an action - here, generating an image with Stable Diffusion XL.

![](../../../../assets/spring-function-calling-chatbot.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant ImageController
    participant AIImageService
    participant AI Endpoints LLM
    participant ImageGenTools
    participant SDXL API

    User->>ImageController: POST /chatbot/image "A cat wizard"
    ImageController->>AIImageService: generate(description)
    AIImageService->>AI Endpoints LLM: Prompt + tools list
    AI Endpoints LLM-->>AIImageService: Tool call: generateImage(prompt, negativePrompt)
    AIImageService->>ImageGenTools: generateImage(prompt, negativePrompt)
    ImageGenTools->>SDXL API: HTTP service client call with prompts
    SDXL API-->>ImageGenTools: Image bytes
    ImageGenTools->>ImageGenTools: Write generated-image.jpeg
    ImageGenTools-->>AIImageService: "Image generated"
    AIImageService->>AI Endpoints LLM: Prompt + tool result
    AI Endpoints LLM-->>AIImageService: Final answer
    AIImageService-->>ImageController: Answer
    ImageController-->>User: Answer

    Note over AI Endpoints LLM,ImageGenTools: The model decides autonomously<br/>when to call the tool
```

### 🎯 What is Function Calling?

Function calling (Tools) allows the AI to:
- 🔧 Execute real-world actions
- 🌐 Access external APIs
- 🤖 Decide when and how to use tools

In this module, you'll call Stable Diffusion XL with an HTTP service client, and expose it as a tool the model can call.

### 📝 Step 5.1: Configure the Stable Diffusion HTTP Client

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

Configure the URL and the authentication of the Stable Diffusion XL API.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Spring Boot configures **HTTP service clients** from **application.properties**: the clients of a group share a base URL, default headers and timeouts, under `spring.http.serviceclient.<group>`. The Stable Diffusion XL API of AI Endpoints is a plain REST API (it is not OpenAI-compatible), so you call it with your own client, in a group named `sdxl`: its URL, and the access token sent as a `Bearer` token in the `Authorization` header. Generating an image takes a few seconds, so raise the read timeout.

The Spring AI starters also bring Reactor Netty to the classpath, and Spring Boot would pick it for these clients: choose the HTTP client of the JDK instead, which avoids Netty's native-access warnings and DNS resolver errors in the logs.

📖 **Documentation**:
- [Spring Boot HTTP Service Interface Clients](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.httpservice)
- [OVHcloud AI Endpoints — Stable Diffusion XL](https://endpoints.ai.cloud.ovh.net/models/stable-diffusion-xl)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.http.serviceclient.sdxl.base-url=${OVH_AI_ENDPOINTS_SD_URL}`
- `spring.http.serviceclient.sdxl.default-header.Authorization=Bearer ${OVH_AI_ENDPOINTS_ACCESS_TOKEN}`
- `spring.http.serviceclient.sdxl.read-timeout=5m`
- `spring.http.clients.imperative.factory=jdk`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-32` in your editor and press **Tab** to insert the HTTP client configuration.

</details>

---

### 📝 Step 5.2: Create the Stable Diffusion Service

**Files to edit**:
- [src/main/java/com/ovhcloud/ai/spring/chatbot/service/StableDiffusionService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/StableDiffusionService.java)
- [src/main/java/com/ovhcloud/ai/spring/chatbot/SpringChatbotApplication.java](src/main/java/com/ovhcloud/ai/spring/chatbot/SpringChatbotApplication.java)

Declare the HTTP client that calls Stable Diffusion XL, and register it in the `sdxl` group.

💡 **Note**: the payload, [SDPayload](src/main/java/com/ovhcloud/ai/spring/chatbot/repository/SDPayload.java), is already in the project.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An **HTTP service interface** describes an HTTP API with annotations: Spring generates its implementation and makes it injectable. `@PostExchange` on a method sends a POST request to the base URL of the group; the `@RequestBody` parameter is serialized to JSON, and a `byte[]` return type receives the raw image. The interface is then registered in a group with `@ImportHttpServices` on a configuration class: here, the application class, which is one.

📖 **Documentation**:
- [Spring Framework HTTP Interface](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html#rest-http-interface)
- [Spring Boot HTTP Service Interface Clients](https://docs.spring.io/spring-boot/reference/io/rest-client.html#io.rest-client.httpservice)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- In `StableDiffusionService`: `@PostExchange(contentType = "application/json")` on a `byte[] generateImage(@RequestBody SDPayload payload)` method
- In `SpringChatbotApplication`: `@ImportHttpServices(group = "sdxl", types = StableDiffusionService.class)` on the class, next to `@SpringBootApplication`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-33` in `StableDiffusionService` and press **Tab** to insert the method, then `spring-34` in `SpringChatbotApplication` for the registration of the interface.

</details>

---

### 📝 Step 5.3: Create the Image Generation Tool

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/ImageGenTools.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/ImageGenTools.java)

Create a tool that the AI service can call.

💡 **Key Concepts**:
- `@Tool`: Describes a method the model can ask to call
- `@ToolParam`: Describes each parameter, so the model knows what to send

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A **tool** is a method annotated with Spring AI's `@Tool`. Its description and the descriptions of its parameters (`@ToolParam`) are sent to the model with the prompt; when the model decides to call the tool, Spring AI invokes the method with the arguments the model chose and sends the result back to the model. Here the method calls Stable Diffusion XL with the HTTP client of Step 5.2 and writes the image to a file.

📖 **Documentation**:
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class: the tool is a Spring bean, injected in the AI service of Step 5.4
- A `private final StableDiffusionService stableDiffusionService` field, set by the constructor
- `@Tool(description = "Tool to create an image with Stable Diffusion XL given a prompt and a negative prompt.")` (`org.springframework.ai.tool.annotation.Tool`) on a public `generateImage` method
- `@ToolParam(description = "Prompt that explains the image") String prompt` and `@ToolParam(description = "Negative prompt that explains what the image must not contains") String negativePrompt`: the parameters
- Inside the method: call `stableDiffusionService.generateImage(new SDPayload(prompt, negativePrompt))`, write the bytes with `Files.write(Path.of("generated-image.jpeg"), image)`, and return a short text for the model, such as `"Image generated"`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-35` in your editor and press **Tab** to insert the class annotation, then `spring-36` for the HTTP client injection, `spring-37` for the `@Tool` method, and `spring-38` for the method body that calls Stable Diffusion and writes the image file.

</details>

---

### 📝 Step 5.4: Create the Image AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIImageService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIImageService.java)

Create a service whose model can call the tool of Step 5.3.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A `ChatClient` sends the tools it knows with every prompt. Register the tool object on the builder with `defaultTools(...)`: Spring AI reads its `@Tool` methods, describes them to the model, and runs the tool-calling loop for you, calling the method each time the model asks for it, until the model gives its final answer. The system message tells the model to create the prompt and the negative prompt itself, and to use the tool.

📖 **Documentation**:
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)
- [Spring AI ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Service` on the class
- The constructor receives the `ChatClient.Builder` and the `ImageGenTools` bean, and builds the `ChatClient` with a system message and `.defaultTools(imageGenTools)`
- System message: `Your are an expert of using the Stable Diffusion XL model. You can use the generateImage function that takes as parameter the prompt (you can optimize it) and the negative prompt (you need to create it from the optimized user prompt).`
- Method signature: `public String generate(String description)`, with the user message `Create an image with stable diffusion XL following this description: {description}` and a synchronous `call().content()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-39` in your editor and press **Tab** to insert the class annotation, then `spring-40` for the `ChatClient` with its tool, and `spring-41` for the `generate` method.

</details>

---

### 📝 Step 5.5: Create the Image REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/ImageController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/ImageController.java)

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/image`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Same synchronous controller as `SimpleController`, with the `image` path: the answer comes once the model has called the tool and the image is written.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class
- A `private final AIImageService aiImageService` field, set by the constructor
- `@PostMapping("image")` on the method: defines a `POST /chatbot/image` endpoint
- Method signature: `public String ask(@RequestBody String description)`, which returns `aiImageService.generate(description)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-42` in your editor and press **Tab** to insert the class annotations, then `spring-43` for the service injection, and `spring-44` for the POST endpoint method.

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
Here is the generated image:
...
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

❌ **Common Issues**: No image but an answer anyway? The model answered without calling the tool: check the `defaultTools(...)` of the `ChatClient`, and make the description more explicit. A `401` from Stable Diffusion means the `Authorization` header of Step 5.1 is missing or wrong.

---

## 🔌 Module 6: MCP Server and Client with Image Generation 🔌

**Goal**: Turn the application into a Model Context Protocol (MCP) server that exposes the image generation tool of Module 5, then call that tool back through an MCP client.

![](../../../../assets/spring-mcp-chatbot.png)

### 🎯 What is MCP?

The Model Context Protocol allows AI models to:
- 🔧 Use external tools
- 🌐 Access real-time data
- 🤝 Interact with services

In this module, you'll expose the image generation tool of Module 5 via MCP, so that any MCP client can call it! Then you'll write such a client in the same application: an AI service that gets its tools from the MCP server instead of a Java class.

💡 **Key Concept**: the Spring AI MCP server publishes the tool callbacks of the application as MCP tools. The `generateImage` tool of Module 5 becomes an MCP tool once it is declared as a `ToolCallbackProvider` bean: there is no new tool to write.

The server and the client speak the **2026-07-28 revision** of the protocol, which Spring AI 2.1 calls `MODERN`: it is stateless, with no handshake, so each request stands on its own.

### 📝 Step 6.1: Add the MCP Server

**File to edit**: [pom.xml](pom.xml)

💡 **Hint**: the dependency needs no `<version>`: it comes from the Spring AI BOM. Restart the application after the change.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

To expose tools via the **Model Context Protocol**, you add the Spring AI MCP server starter. Its Spring MVC flavour serves MCP over Streamable HTTP, on the same port as the REST endpoints of the application.

📖 **Documentation**:
- [Spring AI MCP Server (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-modern-server-boot-starter-docs.html)
- [Model Context Protocol Specification](https://modelcontextprotocol.io/)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- `groupId`: `org.springframework.ai`
- `artifactId`: `spring-ai-starter-mcp-server-webmvc`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-45` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 6.2: Configure the MCP Server

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The MCP server is configured under `spring.ai.mcp.server`: the protocol revision it speaks (`MODERN`, the stateless 2026-07-28 revision), the name it announces to the clients, and the path of its endpoint. Use `/mcp/`, the path of the Quarkus MCP server of the other track: the MCP clients of the workshop, such as the LangChain4j track's, then reach either server with the same URL. The annotation scanner looks for Spring AI's MCP-specific annotations (`@McpTool`, ...), which this application does not use: turn it off.

📖 **Documentation**:
- [Spring AI MCP Server (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-modern-server-boot-starter-docs.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.ai.mcp.server.protocol=MODERN`
- `spring.ai.mcp.server.name=image-generation-server`
- `spring.ai.mcp.server.modern.mcp-endpoint=/mcp/`
- `spring.ai.mcp.server.annotation-scanner.enabled=false`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-46` in your editor and press **Tab** to insert the MCP server configuration.

</details>

---

### 📝 Step 6.3: Publish the Image Generation Tool

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/McpServerConfiguration.java](src/main/java/com/ovhcloud/ai/spring/chatbot/McpServerConfiguration.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The MCP server publishes every **`ToolCallbackProvider`** bean of the application. A `MethodToolCallbackProvider` turns the `@Tool` methods of an object into tool callbacks: give it the `ImageGenTools` bean of Module 5, and `generateImage` becomes an MCP tool, with its description and the descriptions of its parameters.

📖 **Documentation**:
- [Spring AI MCP Server (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-modern-server-boot-starter-docs.html)
- [Spring AI Tool Calling — methods as tools](https://docs.spring.io/spring-ai/reference/api/tools.html#_methods_as_tools)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- A `@Bean` method in the `@Configuration` class, which receives the `ImageGenTools` bean and returns a `ToolCallbackProvider`
- `MethodToolCallbackProvider.builder().toolObjects(imageGenTools).build()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-47` in your editor and press **Tab** to insert the bean.

</details>

---

### 🧪 Step 6.4: Test Your MCP Server

1. **Restart the application** (the dependency of Step 6.1 needs it):
   ```bash
   ./run-spring.sh
   ```
   The logs show `Registered modern tools: 1`: the `generateImage` tool.

2. **Connect an MCP client** to use the tool:

   In the [java-langchain4j](../java-langchain4j) folder, there's an `ImageGenerationMCPChatbot.java` that can connect to your MCP server: it reads the server URL from the `MCP_SERVER_URL` environment variable, `http://localhost:8080/mcp/`.

   See Module 6 in the [Java LangChain4J module](../java-langchain4j/README.md).

   ```bash
   cd ../java-langchain4j && ./run-jbang.sh ImageGenerationMCPChatbot.java
   ```

3. **Try it out**:
   ```
   User: Generate an image of a cat wearing a hat
   ```

✅ **Expected**:
- The AI agent will call your tool through MCP
- An image will be generated
- The file `generated-image.jpeg` will be created in the folder of the Spring application: the tool runs in the server

---

### 🔌 MCP Client: call the tool through the protocol

The Spring application becomes its own MCP client: a new AI service gets the `generateImage` tool from the MCP server, and no longer from the `ImageGenTools` class like in Module 5. The MCP server is the one of Step 6.1, in the same application, so nothing else needs to run; the same client could reach any other MCP server by changing its URL.

![](../../../../assets/spring-mcp-client-chatbot.png)

```mermaid
sequenceDiagram
    participant User
    participant McpController
    participant AIMcpService
    participant MCP Client
    participant AI Endpoints LLM
    participant MCP Server
    participant ImageGenTools
    participant SDXL API

    User->>McpController: POST /chatbot/mcp "A fox reading a map"
    McpController->>AIMcpService: generate(description)
    AIMcpService->>MCP Client: List the tools
    MCP Client->>MCP Server: tools/list (Streamable HTTP, /mcp/)
    MCP Server-->>MCP Client: generateImage
    AIMcpService->>AI Endpoints LLM: Prompt + tools list
    AI Endpoints LLM-->>AIMcpService: Tool call: generateImage(prompt, negativePrompt)
    AIMcpService->>MCP Client: Execute the tool
    MCP Client->>MCP Server: tools/call generateImage
    MCP Server->>ImageGenTools: generateImage(prompt, negativePrompt)
    ImageGenTools->>SDXL API: HTTP service client call with prompts
    SDXL API-->>ImageGenTools: Image bytes
    ImageGenTools->>ImageGenTools: Write generated-image.jpeg
    ImageGenTools-->>MCP Server: "Image generated"
    MCP Server-->>MCP Client: Tool result
    MCP Client-->>AIMcpService: Tool result
    AIMcpService->>AI Endpoints LLM: Prompt + tool result
    AI Endpoints LLM-->>AIMcpService: Final answer
    AIMcpService-->>McpController: Answer
    McpController-->>User: Answer

    Note over MCP Client,MCP Server: The AI service only knows the MCP client:<br/>the tool could live in any other application
```

### 📝 Step 6.5: Add the MCP Client

**File to edit**: [pom.xml](pom.xml)

💡 **Hint**: no `<version>` either. Restart the application after the change.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The Spring AI MCP client starter creates the clients of the MCP connections declared in the configuration, and a `SyncMcpToolCallbackProvider` bean that turns the tools of their servers into tool callbacks for a `ChatClient`.

📖 **Documentation**:
- [Spring AI MCP Client (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html)

</details>

<details>
<summary>🧩 Hint 2 — Key dependency</summary>

- `groupId`: `org.springframework.ai`
- `artifactId`: `spring-ai-starter-mcp-client`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-48` in your editor and press **Tab** to insert the Maven dependency block.

</details>

---

### 📝 Step 6.6: Configure the MCP Client

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Each MCP connection is declared under a name of your choice, here `image`: the URL of the server, the path of its endpoint, and the protocol revision. The server is the one of Step 6.2, in this same application. A `MODERN` client does not contact the server at startup: it lists the tools on the first question that needs them, once the application is up.

📖 **Documentation**:
- [Spring AI MCP Client (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.ai.mcp.client.streamable-http.connections.image.url=http://localhost:${server.port:8080}`
- `spring.ai.mcp.client.streamable-http.connections.image.endpoint=/mcp/`
- `spring.ai.mcp.client.streamable-http.connections.image.protocol=MODERN`
- `spring.ai.mcp.client.annotation-scanner.enabled=false`: like the server's, the client's annotation scanner looks for annotations this application does not use

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-49` in your editor and press **Tab** to insert the MCP client configuration.

</details>

---

### 📝 Step 6.7: Create the MCP AI Service

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIMcpService.java](src/main/java/com/ovhcloud/ai/spring/chatbot/service/AIMcpService.java)

Create an AI service, like `AIImageService`, whose tools come from the MCP client.

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

This is `AIImageService` with one difference: instead of the `ImageGenTools` object, the `ChatClient` receives the tool callbacks of the MCP client, still with `defaultTools(...)`, which also accepts a `ToolCallbackProvider`. Inject the `SyncMcpToolCallbackProvider` that the MCP client starter builds from the connection of Step 6.6: you write no code for it, and each of its tool callbacks sends a `tools/call` request over HTTP to the URL of that connection, here this same application, in real life a remote MCP server. Inject it by its type, `SyncMcpToolCallbackProvider`, and not by `ToolCallbackProvider`: the `ToolCallbackProvider` bean of Step 6.3 is the server side, it publishes `ImageGenTools` and calls nothing. Only this `ChatClient` gets the MCP tools: the other chatbots of the application are not affected.

📖 **Documentation**:
- [Spring AI MCP Client (2026-07-28 revision)](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html)
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Service` on the class
- The constructor receives the `ChatClient.Builder` and the `SyncMcpToolCallbackProvider` (`org.springframework.ai.mcp`), and builds the `ChatClient` with the system message of `AIImageService` and `.defaultTools(mcpTools)`
- Method signature: `public String generate(String description)`, with the same user message as `AIImageService`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-50` in your editor and press **Tab** to insert the class annotation, then `spring-51` for the `ChatClient` with the MCP tools, and `spring-52` for the `generate` method.

</details>

---

### 📝 Step 6.8: Create the MCP REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/McpController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/McpController.java)

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/mcp`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Same synchronous controller as `ImageController`, with the `mcp` path.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class
- A `private final AIMcpService aiMcpService` field, set by the constructor
- `@PostMapping("mcp")` on the method, `public String ask(@RequestBody String description)`, which returns `aiMcpService.generate(description)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-53` in your editor and press **Tab** to insert the class annotations, then `spring-54` for the service injection, and `spring-55` for the POST endpoint method.

</details>

---

### 🧪 Step 6.9: Test Your MCP Client

Run the test script:

```bash
./curl-mcp-chatbot.sh
```
You should see:
```bash
💬: A fox reading a map, in a misty forest
🤖: 
Here is the generated image based on your description:
...
🖼️  See the generated-image.jpeg file
```

✅ **Expected**:
- The logs show the prompt and the negative prompt, as in Module 5: the same tool ran, called through MCP
- The file `generated-image.jpeg` is created (or replaced) in the project folder

❌ **Common Issues**:
- At startup, two warnings are expected: `Found MCP Clients. The MCP Client tools will not be exposed by the MCP Server` (the server does not publish the tools it reaches as a client, which avoids a loop), and `HmacRequestStateCodec: no key configured` (a stateless server seals its request state with a key; without one configured, it generates one per process, which is fine for a single instance)
- A `404` from the MCP server: check the `/mcp/` path, on the server (Step 6.2) and on the client connection (Step 6.6)

---

## 🔄 Module 7: Agent Loop with Image Generation 🔄

**Goal**: Build an image generator made of agents that cooperate in a loop: one writes the Stable Diffusion XL prompts, one generates the image, and one scores it. The loop stops when the critic is satisfied.

![](../../../../assets/spring-image-generator-agent.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant AgentController
    participant ImageLoopAgent
    participant PromptRefiner
    participant ImageGenerator
    participant VisionCritic
    participant AI Endpoints LLM
    participant Vision Model
    participant SDXL API

    User->>AgentController: POST /chatbot/agent "A lighthouse in a storm"
    AgentController->>ImageLoopAgent: generate(userRequest)

    Note over ImageLoopAgent: Iteration 1

    ImageLoopAgent->>PromptRefiner: refinePrompt(userRequest, feedback)
    PromptRefiner->>AI Endpoints LLM: Generate optimized SDXL prompts
    AI Endpoints LLM-->>PromptRefiner: JSON answer
    PromptRefiner-->>ImageLoopAgent: SdxlPrompts (prompt + negativePrompt)

    ImageLoopAgent->>ImageGenerator: generateImage(sdxlPrompts)
    ImageGenerator->>SDXL API: HTTP service client call with prompts
    SDXL API-->>ImageGenerator: Image bytes
    ImageGenerator-->>ImageLoopAgent: Path of generated-image.jpeg

    ImageLoopAgent->>VisionCritic: critique(userRequest, imagePath)
    VisionCritic->>Vision Model: User request + image
    Vision Model-->>VisionCritic: JSON answer
    VisionCritic-->>ImageLoopAgent: Critique (score + feedback)

    ImageLoopAgent->>ImageLoopAgent: score >= 0.8?

    alt score < 0.8 and iterations < 3
        Note over ImageLoopAgent: Loop again with the critic's feedback
        ImageLoopAgent->>PromptRefiner: refinePrompt(userRequest, critique.feedback)
        ImageLoopAgent->>ImageGenerator: generateImage(sdxlPrompts)
        ImageLoopAgent->>VisionCritic: critique(userRequest, imagePath)
    end

    ImageLoopAgent-->>AgentController: Critique (last score + feedback)
    AgentController-->>User: "Final score: ..."

    Note over PromptRefiner,VisionCritic: Refine → Generate → Critique → Repeat
```

### 🎯 What is an Agent Loop?

An **agent** is a component with a single role. An AI agent is a `ChatClient` whose system message gives that role, and whose answer is mapped onto a record; a non-AI agent is plain Java code. A **loop** runs the agents in order, again and again, until an exit condition is met or a maximum number of iterations is reached:

1. 🧠 **PromptRefiner** (AI agent, default model): creates the Stable Diffusion XL prompts from the user request and the critic's feedback
2. 🎨 **ImageGenerator** (non-AI agent, plain Java): calls Stable Diffusion XL with the HTTP client of Module 5 and returns the path of the image file
3. 👁️ **VisionCritic** (AI agent, vision model): looks at the image and returns a score and a feedback

The agents exchange two records, already written for you in the `repository` package next to `SDPayload`: [SdxlPrompts](src/main/java/com/ovhcloud/ai/spring/chatbot/repository/SdxlPrompts.java) (`prompt`, `negativePrompt`) and [Critique](src/main/java/com/ovhcloud/ai/spring/chatbot/repository/Critique.java) (`score`, `feedback`). A `ChatClient` call that ends with `entity(...)` maps the JSON answer of the model onto a record: Spring AI adds the expected JSON format to the prompt, and the system messages ask for that same JSON shape.

**Spring AI has no agent API**: no annotation or builder declares a loop, a sequence or a supervisor. Its documentation presents agents as **patterns** you write with `ChatClient`, after Anthropic's [Building Effective Agents](https://www.anthropic.com/engineering/building-effective-agents): this loop is the *evaluator-optimizer* pattern, a generator and an evaluator that run until the evaluation is good enough. So the loop of this module is a plain `for` loop: the state that the agents share is a few local variables, and the exit condition an `if`.

This is the agent of Module 7 of the [Java LangChain4j module](../java-langchain4j/README.md) and of the [Quarkus module](../java-quarkus/README.md), where `langchain4j-agentic` declares the same loop (`loopBuilder()`, `@LoopAgent`, `@ExitCondition`) and shares the state through an `AgenticScope`. Compare both versions: what the framework does for you there, you write here.

> **Note**: an agent API, **Spring AI Agent**, starts incubating at the end of 2026 as a separate Spring project, planned to join Spring AI 3.0 (see the [Spring AI 2.1.0 announcement](https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now)).

### 📝 Step 7.1: Configure the Vision Model

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The critic must see the image, so it needs a vision model, whereas the other agents use the chat model of Step 1.1. The vision model is served by AI Endpoints with the same OpenAI-compatible API, the same URL and the same token: only the model name changes, read from the `OVH_AI_ENDPOINTS_VLLM_MODEL` environment variable. Spring AI auto-configures a single chat model, so the vision agent will switch to the vision model in the options of its own `ChatClient` (Step 7.4): here you only declare the model name, as a property of the application.

📖 **Documentation**:
- [Spring AI OpenAI Chat — runtime options](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)
- [Spring Boot externalized configuration](https://docs.spring.io/spring-boot/reference/features/external-config.html)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `workshop.vision.model=${OVH_AI_ENDPOINTS_VLLM_MODEL}`: a property of the application, not of Spring AI

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-56` in your editor and press **Tab** to insert the vision model property.

</details>

---

### 📝 Step 7.2: Create the PromptRefiner Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/PromptRefiner.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/PromptRefiner.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An AI agent built like the services of the previous modules: a `ChatClient` with a system message, here the role of a prompt engineer for Stable Diffusion XL. The call ends with `entity(SdxlPrompts.class)` instead of `content()`: Spring AI appends the JSON format of the record to the prompt and maps the JSON answer onto it.

📖 **Documentation**:
- [Spring AI Structured Output](https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html)
- [Spring AI ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class, and a `ChatClient` built in the constructor with `.defaultSystem(...)`: you are an expert prompt engineer for Stable Diffusion XL, create or refine a prompt and a negative prompt, use the critic's feedback, answer with ONLY a JSON object with the `prompt` and `negativePrompt` string fields
- Method signature: `public SdxlPrompts refinePrompt(String userRequest, String feedback)`
- User message: `User request: "{userRequest}"`, `Previous critic feedback: "{feedback}"`, `Create optimized Stable Diffusion XL prompts for this request.`, with a `.param(...)` for each parameter
- End the call with `.call().entity(SdxlPrompts.class)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-57` in your editor and press **Tab** to insert the class annotation, then `spring-58` for the `ChatClient`, and `spring-59` for the `refinePrompt` method.

</details>

---

### 📝 Step 7.3: Create the ImageGenerator Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageGenerator.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageGenerator.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

A **non-AI agent**: plain Java code, no model call. It does what the tool of Module 5 does, calling Stable Diffusion XL with the HTTP client and writing the image file, but it takes the `SdxlPrompts` of the PromptRefiner and returns the **path** of the file, which the VisionCritic reads next.

📖 **Documentation**:
- [Spring Framework HTTP Interface](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html#rest-http-interface)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class, and the `StableDiffusionService` of Module 5 injected through the constructor
- Method signature: `public Path generateImage(SdxlPrompts sdxlPrompts) throws IOException`
- Inside the method: `stableDiffusionService.generateImage(new SDPayload(sdxlPrompts.prompt(), sdxlPrompts.negativePrompt()))`, then `Files.write(Path.of("generated-image.jpeg"), image)`, which returns the path

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-60` in your editor and press **Tab** to insert the class annotation, then `spring-61` for the HTTP client injection, and `spring-62` for the `generateImage` method.

</details>

---

### 📝 Step 7.4: Create the VisionCritic Agent

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/VisionCritic.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/VisionCritic.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

An AI agent on the **vision model**: its `ChatClient` gets default options that replace the model of Step 1.1 by the one of Step 7.1, and a temperature of 0 for a stable judgement. Only this `ChatClient` uses them: the `ChatClient.Builder` Spring injects is a new one for each bean.

The image travels with the user message, as a **media**: Spring AI reads the file and sends its content, encoded in base64, with its MIME type. AI Endpoints cannot read a file on your machine, so the path alone would not be enough. The call ends with `entity(Critique.class)`.

📖 **Documentation**:
- [Spring AI Multimodality](https://docs.spring.io/spring-ai/reference/api/multimodality.html)
- [Spring AI Structured Output](https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class; the constructor receives the `ChatClient.Builder` and the model name with `@Value("${workshop.vision.model}") String visionModel`
- `.defaultOptions(OpenAiChatOptions.builder().model(visionModel).temperature(0.0))` on the builder, then `.defaultSystem(...)`: you are an expert image critic, judge how well the image matches the request, answer with ONLY a JSON object with a `score` between 0.0 and 1.0 and a `feedback` string
- Method signature: `public Critique critique(String userRequest, Path image)`
- In the user message: `.text(...)` and `.param("userRequest", userRequest)`, then `.media(MimeTypeUtils.IMAGE_JPEG, new FileSystemResource(image))`
- End the call with `.call().entity(Critique.class)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-63` in your editor and press **Tab** to insert the class annotation, then `spring-64` for the `ChatClient` on the vision model, and `spring-65` for the `critique` method.

</details>

---

### 📝 Step 7.5: Create the Agent Loop

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageLoopAgent.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageLoopAgent.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The loop calls the three agents in order, at most 3 times: refine the prompts, generate the image, critique it. It stops as soon as the score reaches 0.8; otherwise the critic's feedback goes to the PromptRefiner of the next iteration. It returns the last critique.

📖 **Documentation**:
- [Spring AI — Building Effective Agents (evaluator-optimizer)](https://docs.spring.io/spring-ai/reference/api/effective-agents.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class, and the three agents injected through the constructor
- Method signature: `public Critique generate(String userRequest) throws IOException`
- Start with `String feedback = "No previous feedback - this is the first iteration."`
- A `for` loop of 3 iterations: `promptRefiner.refinePrompt(userRequest, feedback)`, `imageGenerator.generateImage(sdxlPrompts)`, `visionCritic.critique(userRequest, image)`; log the score and the feedback; `break` if `critique.score() >= 0.8`, else `feedback = critique.feedback()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-66` in your editor and press **Tab** to insert the class annotation, then `spring-67` for the agents injection, and `spring-68` for the loop.

</details>

---

### 📝 Step 7.6: Create the Agent REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/AgentController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/AgentController.java)

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/agent`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Same synchronous controller as `ImageController`: it calls the loop and returns the last score and feedback of the critic.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class, and the `ImageLoopAgent` injected through the constructor
- `@PostMapping("agent")` on `public String ask(@RequestBody String userRequest) throws IOException`
- Return `"Final score: %s - %s".formatted(critique.score(), critique.feedback())`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-69` in your editor and press **Tab** to insert the class annotations, then `spring-70` for the agent injection, and `spring-71` for the POST endpoint method.

</details>

---

### 🧪 Step 7.7: Test Your Agent Loop

Run the test script:

```bash
./curl-agent-chatbot.sh
```

The loop can take a few minutes: each iteration calls the model, Stable Diffusion XL and the vision model. Follow it in the application logs:

```bash
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
🧑‍⚖️ Critic score: 0.4
📊 Feedback: ...
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
🧑‍⚖️ Critic score: 0.8
📊 Feedback: ...
```

The answer is the last score and feedback of the critic, and `generated-image.jpeg` holds the last image.

✅ **Expected**:
- One to three iterations, each one with a new prompt built from the previous feedback
- The loop stops as soon as the score reaches 0.8, or after 3 iterations

❌ **Common Issues**:
- A JSON parsing error on `SdxlPrompts` or `Critique`: the model did not answer with the expected JSON shape; run it again. An `Unexpected end-of-input` means the answer was cut: check that the `max-completion-tokens` line is deleted (Step 4.1)
- An error about the vision model: check the `workshop.vision.model` property and the `OVH_AI_ENDPOINTS_VLLM_MODEL` environment variable

---

## 🧑‍💼 Module 8: Supervisor Agent with Image Generation 🧑‍💼

**Goal**: Let a model orchestrate the agents of Module 7: a supervisor decides which agent to call, with which arguments, and when the image is good enough.

![](../../../../assets/spring-supervisor-image-generator-agent.png)

### 🎯 Architecture Overview

```mermaid
sequenceDiagram
    participant User
    participant SupervisorController
    participant ImageSupervisor
    participant Supervisor Model
    participant SupervisorTools
    participant Agents as Module 7 agents

    User->>SupervisorController: POST /chatbot/supervisor "A red bicycle on a beach"
    SupervisorController->>ImageSupervisor: invoke(request)
    ImageSupervisor->>Supervisor Model: Workflow + request + tools (refinePrompt, generateImage, critique)

    loop Until the model answers without a tool call
        Supervisor Model-->>ImageSupervisor: Tool call, with its arguments
        ImageSupervisor->>SupervisorTools: refinePrompt / generateImage / critique
        SupervisorTools->>Agents: PromptRefiner / ImageGenerator / VisionCritic
        Agents-->>SupervisorTools: SdxlPrompts / image path / Critique
        SupervisorTools-->>ImageSupervisor: Tool result (as JSON text)
        ImageSupervisor->>Supervisor Model: Previous messages + tool result
    end

    Supervisor Model-->>ImageSupervisor: Summary of the process
    ImageSupervisor-->>SupervisorController: Summary
    SupervisorController-->>User: Summary

    Note over Supervisor Model,SupervisorTools: The model chooses the next agent at each step
```

### 🎯 What is a Supervisor Agent?

The loop of Module 7 is a **workflow**: the order of the agents and the exit condition are written in the code. A **supervisor** is an agent whose plan is made by a model: at each step, the model sees the request, the instructions to follow, the results of the previous calls, and the list of the agents it can call, with their description and arguments. It answers with the next agent to call and its arguments, or with its final answer.

With Spring AI, this is **tool calling**, the mechanism of Module 5: the agents of Module 7 become the tools of a `ChatClient`, whose system message holds the workflow. The `ChatClient` runs the tool-calling loop itself, calling a tool each time the model asks for one, until the model answers with text: the summary of the process.

| | Module 7: `ImageLoopAgent` | Module 8: `ImageSupervisor` |
|---|---|---|
| Order of the agents | Fixed, written in the `for` loop | Chosen by the model at each step |
| Stop | Score ≥ 0.8, or 3 iterations | The model answers without a tool call, or the tool call limit is reached |
| Arguments of the agents | Passed by the Java code | Written by the model, from the results of the previous calls |
| Answer | The last `Critique` | The summary the model writes |

The tools return short text to the supervisor's model: the prompts, the **path** of the image, the score and the feedback. The image itself never reaches the supervisor's model: the critique tool reads the file from its path and sends it to the vision model only. A tool returning the image would send it, encoded in base64, as text in the supervisor's prompt.

This is the agent of Module 8 of the [Java LangChain4j module](../java-langchain4j/README.md) and of the [Quarkus module](../java-quarkus/README.md), where `langchain4j-agentic` provides the supervisor (`supervisorBuilder()`, `@SupervisorAgent`), its planner prompt and its shared state. In Spring AI, this is the *orchestrator-workers* pattern of [Building Effective Agents](https://docs.spring.io/spring-ai/reference/api/effective-agents.html), written with the tool calling of the `ChatClient`.

> **Note**: a supervisor makes one model call per step on top of the agents' own calls: it is slower and costs more tokens than the loop of Module 7, and its path can change from one run to the next.

### 📝 Step 8.1: Limit the Number of Tool Calls

**File to edit**: [src/main/resources/application.properties](src/main/resources/application.properties)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Nothing in the code stops a supervisor's model that keeps calling tools. Spring AI 2.1 limits the number of tool calls of a single question: 3 full iterations take 9 calls (refine, generate, critique, 3 times), so a limit of 10 lets the workflow finish and stops a model that loops. When the limit is reached, Spring AI can either throw an exception or tell the model, which then writes its summary with what it has: choose the second. The limit applies to every `ChatClient` of the application; the chatbots of Modules 5 and 6 make a single tool call, so it does not change them.

📖 **Documentation**:
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)
- [Spring AI 2.1.0 announcement — tool call limits](https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now)

</details>

<details>
<summary>🧩 Hint 2 — Key properties</summary>

- `spring.ai.tools.limits.max-total-tool-calls=10`: the maximum number of tool calls of a single question
- `spring.ai.tools.limits.on-limit-exceeded=RETURN_ERROR_RESPONSE`: tell the model, rather than throw an exception (`THROW`, the default)

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippet (last resort!)</summary>

Type `spring-72` in your editor and press **Tab** to insert the tool call limits.

</details>

---

### 📝 Step 8.2: Expose the Agents as Tools

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/SupervisorTools.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/SupervisorTools.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The supervisor's model calls the agents of Module 7 through tools, as the model of Module 5 calls the image generation tool: one `@Tool` method for each agent, whose description says what the agent does. Each method delegates to its agent and returns its result: Spring AI sends it to the model as JSON. The arguments are those the model needs to chain the agents: the prompts that `refinePrompt` returned go to `generateImage`, and the path that `generateImage` returned goes to `critique`.

📖 **Documentation**:
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class, and the `PromptRefiner`, `ImageGenerator` and `VisionCritic` of Module 7 injected through the constructor
- `@Tool(description = "Creates or refines Stable Diffusion XL prompts from a user request and optional critic feedback")` on `public SdxlPrompts refinePrompt(String userRequest, String feedback)`, which calls the PromptRefiner
- `@Tool(description = "Creates an image with Stable Diffusion XL given a prompt and a negative prompt, and returns the path of the image file")` on `public String generateImage(String prompt, String negativePrompt)`, which calls the ImageGenerator with `new SdxlPrompts(prompt, negativePrompt)` and returns the path as a `String`
- `@Tool(description = "Critiques the generated image against the original user request and provides a score and feedback")` on `public Critique critique(String userRequest, String imagePath)`, which calls the VisionCritic with `Path.of(imagePath)`
- A `@ToolParam(description = ...)` on each parameter, and a log line in each tool to follow the supervisor's decisions

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-73` in your editor and press **Tab** to insert the class annotation, then `spring-74` for the agents injection, and `spring-75` for the three tools.

</details>

---

### 📝 Step 8.3: Create the Supervisor

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageSupervisor.java](src/main/java/com/ovhcloud/ai/spring/chatbot/agent/ImageSupervisor.java)

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

The supervisor is a `ChatClient` on the chat model, with the workflow as system message and the `SupervisorTools` as tools. The workflow is an instruction to the model, not code: call `refinePrompt`, then `generateImage` with the prompts it returned, then `critique` with the image path; start again with the critic's feedback while the score is below 0.8, at most 3 times; then write a summary that includes the final score.

📖 **Documentation**:
- [Spring AI — Building Effective Agents (orchestrator-workers)](https://docs.spring.io/spring-ai/reference/api/effective-agents.html)
- [Spring AI ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@Component` on the class; the constructor receives the `ChatClient.Builder` and the `SupervisorTools`, and builds the `ChatClient` with `.defaultSystem(...)` (the workflow) and `.defaultTools(supervisorTools)`
- Method signature: `public String invoke(String request)`, which returns `chatClient.prompt().user(request).call().content()`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-76` in your editor and press **Tab** to insert the class annotation, then `spring-77` for the `ChatClient` with the workflow and the tools, and `spring-78` for the `invoke` method.

</details>

---

### 📝 Step 8.4: Create the Supervisor REST Controller

**File to edit**: [src/main/java/com/ovhcloud/ai/spring/chatbot/SupervisorController.java](src/main/java/com/ovhcloud/ai/spring/chatbot/SupervisorController.java)

💡 **REST Endpoint**: `POST http://localhost:8080/chatbot/supervisor`

<details>
<summary>🔎 Hint 1 — What concept to use</summary>

Same synchronous controller as `AgentController`: it calls the supervisor and returns its summary.

📖 **Documentation**:
- [Spring MVC Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html)

</details>

<details>
<summary>🧩 Hint 2 — Key annotations & methods</summary>

- `@RestController` and `@RequestMapping("/chatbot")` on the class, and the `ImageSupervisor` injected through the constructor
- `@PostMapping("supervisor")` on `public String ask(@RequestBody String request)`, which returns `imageSupervisor.invoke(request)`

</details>

<details>
<summary>🎁 Hint 3 — VS Code snippets (last resort!)</summary>

Type `spring-79` in your editor and press **Tab** to insert the class annotations, then `spring-80` for the supervisor injection, and `spring-81` for the POST endpoint method.

</details>

---

### 🧪 Step 8.5: Test Your Supervisor

Run the test script:

```bash
./curl-supervisor-chatbot.sh
```

Follow the decisions of the supervisor in the application logs:

```bash
🧑‍💼 Supervisor calls refinePrompt
🧑‍💼 Supervisor calls generateImage
🏞️ Generating image with prompt: ...
🖼️  Image generated: generated-image.jpeg
🧑‍💼 Supervisor calls critique
🧑‍⚖️ Critic score: 0.9
```

The answer is the summary written by the supervisor's model, for example:

```bash
**Process Summary**

1. **Prompt Refinement (Iteration 1)**
   - Created a detailed, hyper‑realistic prompt describing a red bicycle on a beach at sunset...
2. **Image Generation**
3. **Critique**
   - The critic gave a **score of 0.9** (above the 0.8 threshold).

Since the score meets the required quality level, no further iterations were needed.
```

✅ **Expected**:
- The supervisor calls `refinePrompt`, `generateImage` and `critique`, in that order, and starts again while the score is below 0.8
- The file `generated-image.jpeg` holds the last image

❌ **Common Issues**:
- The summary says the tool call limit was reached: the supervisor made more than 10 tool calls. It stops there and summarizes what it has: run it again, or raise `max-total-tool-calls` (Step 8.1)
- The model calls `generateImage` or `critique` with made-up arguments: make the workflow more explicit about passing the prompts and the image path from one tool to the next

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
- 🔐 Add user authentication and use real user IDs as session ids for memory
- 📊 Index several documents and store the embeddings in a persistent vector store (pgvector, Redis…)
- 🎨 Create additional tools (weather, database queries, etc.)
- 🌐 Deploy to production with container images

### 📚 Additional Resources

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/index.html)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/index.html)
- [OVHcloud AI Endpoints](https://endpoints.ai.cloud.ovh.net/)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [Spring AI — Building Effective Agents](https://docs.spring.io/spring-ai/reference/api/effective-agents.html)

### 💬 Need Help?

- Check the solutions in [solutions/chatbot/java/java-spring-ai](../../../../solutions/chatbot/java/java-spring-ai)
- Ask the workshop facilitator
- Consult the documentation links provided throughout

---

**Happy coding! 🌱🤖**
