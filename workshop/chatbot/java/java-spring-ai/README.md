## 🌱 Spring AI module for AI Endpoints workshop 🌱

**ℹ️ All solutions to this part are in the [solutions/chatbot/java/java-spring-ai](../../../../solutions/chatbot/java/java-spring-ai) folder. ℹ️**

### ⚠️ Prerequisites ⚠️

If you use [Coder CDE](https://coder.com/) to open this project, all prerequisites are managed for you.  
In the other case you need: 
 - Java 25 
 - [Maven 3.9.x](https://maven.apache.org/download.cgi)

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

The connection to AI Endpoints is already in [src/main/resources/application.properties](src/main/resources/application.properties): every OpenAI-compatible model of the application shares the same base URL and access token, read from environment variables. The same file turns off the OpenAI model types the workshop does not use (speech, transcription, image, moderation, decision): the OpenAI starter would otherwise create all of them at startup.

### ▶️ Start the Application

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
