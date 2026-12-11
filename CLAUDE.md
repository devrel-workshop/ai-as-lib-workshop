# CLAUDE.md

Workshop teaching Java developers to use AI models, built around OVHcloud AI Endpoints.
Three technology tracks: **JBang + LangChain4j** (scripts), **Quarkus + Quarkus LangChain4j** (Maven app) and **Spring Boot + Spring AI** (Maven app).

## The mirror structure — the single most important rule

Every exercise exists **twice**, and the two copies must stay in lockstep:

| | |
|---|---|
| `workshop/…` | the **skeleton** the attendee fills in: same file, bodies replaced by a `// java-NN` / `// quarkus-NN` / `// spring-NN` marker and a TODO comment. JBang skeletons keep the solution's imports; Quarkus and Spring AI skeletons carry only the imports of the code they already contain (a logger field, a pre-filled class body), never those of the code the attendee writes, because some classes come from a dependency the attendee adds during the exercise and an import of them would not compile — the IDE adds imports as the attendee writes |
| `solutions/…` | the **complete, working** code |

```
workshop/chatbot/java/java-langchain4j/   ←→  solutions/chatbot/java/java-langchain4j/   (JBang scripts)
workshop/chatbot/java/java-quarkus/       ←→  solutions/chatbot/java/java-quarkus/       (Maven module)
workshop/chatbot/java/java-spring-ai/     ←→  solutions/chatbot/java/java-spring-ai/     (Maven module)
```

**A code change lands in three places, not one:**

1. the **solution** file,
2. the matching **skeleton** file (keep the `// java-NN` / `// quarkus-NN` / `// spring-NN` marker and the TODO comment intact — they are the attendee's roadmap),
3. the **snippet** that hands out that exact code as the level-3 hint.

Plus the **README** whenever it quotes the code, a version number, or a console output.

Forgetting one of the three is the recurring failure mode here: attendees hit a hint that no longer matches the solution.

### Markers

`// java-NN` (LangChain4j track), `// quarkus-NN` (Quarkus track) and `// spring-NN` (Spring AI track) are the join key between skeleton, snippet prefix, and README hint. They are sequential and referenced by name in the READMEs ("Type `quarkus-17` and press Tab"). **Never renumber them** — renumbering silently invalidates every README reference. One deliberate exception: on 2026-11-24 the Quarkus markers were renumbered once, when the track was reordered to follow the LangChain4j track (simple → streaming → memory → RAG → tools → MCP → agents); skeletons, solutions, snippets and README were changed together. A second one on 2026-11-27, before the branch was pushed: `quarkus-51`…`quarkus-55` (agent loop and its REST resource) became `quarkus-53`…`quarkus-57` to make room for the `ImageLoader` and critique sequence steps of Module 7, which freed the two Module 8 markers of the removed `GenerateImageSequence`, so Module 8 kept `quarkus-58`…`quarkus-62`. Refer to a snippet by its stable name suffix (`quarkus-NN-dep-mcp`) rather than its number in prose outside the README.

### Deliberate divergences — do not "fix" these

Some differences between the teaching path (README hints + snippets) and the reference solution are **pedagogical devices**, not drift. Never align them, and add any new one here so the next reader does not undo it:

| Divergence | Why |
|---|---|
| `max-completion-tokens`: **512** in the `quarkus-01` snippet and the README hints of Module 1, **deleted** by the README at Step 4.1, **absent** from the solution's `application.properties` | Attendees are meant to hit the consequence first-hand. With a reasoning model such as `gpt-oss-120b`, `max_completion_tokens` also covers reasoning tokens, so 512 can be exhausted before any answer is emitted — which is what the README's "if you see nothing, check max tokens" troubleshooting note refers to. The limit is lifted at Step 4.1, as the LangChain4j track does from its RAG module on (commit `f326603`): the RAG answer is cut before the agenda, and the agents' JSON outputs (`SdxlPrompts`) are cut and fail to parse. The Quarkus config is global, so the deletion is a README instruction, not part of the `quarkus-17` snippet, which only adds lines. The solution shows the final state. The Spring AI track applies the same device: **512** in the `spring-01` snippet, deleted by its README at Step 4.1, absent from its solution. |
| The Spring AI skeleton **does not start until Step 1.1**, and carries **no `contextLoads` test** (the solution does) | The Spring AI OpenAI starter creates its chat and embedding models at startup, and each one fails without an API key (`At least one credential source must be specified`). The connection (`spring.ai.openai.base-url` / `api-key`) is in the `spring-01` snippet, as the connection is in `quarkus-01` (maintainer's choice, 2026-11-30), so the README starts the application after Step 1.1. The skeleton's `application.properties` comes pre-filled only with `spring.ai.model.{audio.speech,audio.transcription,decision,image,moderation}=none`, which keeps the startup to the two model types the workshop uses. A `contextLoads` test in the skeleton would fail in `bin/preflight.sh` for that same missing key, so the skeleton has none: preflight compiles it, and the solution's test checks the wiring. Do not add the test back to the skeleton. |
| Agent records (`SdxlPrompts`, `Critique` in modules 7 and 8) are obtained by **prompting**, not by enabling `RESPONSE_FORMAT_JSON_SCHEMA` on the OpenAI models as the LangChain4j structured-outputs docs recommend | The docs' recommendation assumes a model that honours `response_format: json_schema`. Probed on AI Endpoints on 2026-09-07 (`gpt-oss-120b` and `Qwen2.5-VL-72B-Instruct`): with `strictJsonSchema(true)` the calls time out or return degenerate fields (a 21 000-character negative prompt, an empty one); with `strictJsonSchema(false)` `negativePrompt` comes back `null`. The documented fallback — LangChain4j appends JSON format instructions to the user message — is what works here, and the explicit JSON format in the `@SystemMessage` reinforces it. Re-probe before switching; see `docs/upgrades/2026-09-07-langchain4j-1.20.0.md`. |
| Spring AI track: the agent records come from `.call().entity(SdxlPrompts.class)` / `entity(Critique.class)`, Spring AI's default `BeanOutputConverter`, which appends the JSON format to the prompt; never `entity(..., spec -> spec.useProviderStructuredOutput())` | Same reason as the row above: `useProviderStructuredOutput()` sends a `json_schema` response format, the path that misbehaved on AI Endpoints. The system messages describe the JSON shape in words (a JSON example with braces also works in a system message without parameters, verified 2026-11-30). |
| Spring AI Modules 7 and 8 have **no agent API**: the loop is a `for` loop in `ImageLoopAgent`, the agents are plain `@Component`s, and there is no `ImageLoader` nor `critique` sequence (`VisionCritic` reads the image file itself, from the path `ImageGenerator` returns) | Spring AI 2.1 ships no agent API: its documentation presents agents as patterns written with `ChatClient` (*Building Effective Agents*: the loop is the evaluator-optimizer). The maintainer chose this over `langchain4j-agentic` declared as Spring beans and over the community `spring-ai-agent-utils` (2026-11-30). The Quarkus `ImageLoader` exists because a supervisor sends the last sub-agent's `toString()` to its model; here nothing returns the image to a model as text, so the split is not needed. **Rewrite both modules once Spring AI Agent** (incubating from December 2026, planned for Spring AI 3.0) **publishes an API**, not before. |
| Quarkus Module 4 builds its RAG by hand (`RagAugmentorSupplier` + `@RegisterAiService(retrievalAugmentor = …)`) instead of using `quarkus-langchain4j-easy-rag` | Easy RAG registers a `RetrievalAugmentor` bean, and `@RegisterAiService` picks such a bean up by default (`BeanIfExistsRetrievalAugmentorSupplier`): every other chatbot of the track would silently become a RAG chatbot. The explicit supplier is scoped to `AIRagService` only, and indexes on the first question so that startup — and therefore `bin/preflight.sh` — calls no model. That lazy ingestion is also why `RagResource` is `@Blocking`. |
| Quarkus Modules 7 and 8 organise the image agents differently from the LangChain4j track: `ImageGenerator` returns the image **path** (`outputKey = "imagePath"`), and a `@SequenceAgent` named `critique` runs a non-AI `ImageLoader` (path → `ImageContent` under `imageBase64`) then `VisionCritic`. The LangChain4j track instead wraps `ImageGenerator` in a sequence whose `.output()` builds the `ImageContent` | A supervisor sends the **output of the last sub-agent** to its model as text: `SupervisorPlanner` (langchain4j-agentic 1.19.3) puts `output().toString()` in the planner's user message, and the planner keeps a chat memory. `ImageContent.toString()` contains the whole base64 image, so any sub-agent of the supervisor that returns the image sends the whole image to the model as base64 text (not measured: the direct wiring was never run, the cause was read in the source). With this design no agent the supervisor calls returns the image: it stays in the AgenticScope, where `VisionCritic` reads it, and each agent keeps a single role. The same `critique` sequence serves the loop (Module 7) and the supervisor (Module 8). A local path cannot replace the `ImageContent` either: `@ImageUrl` and the OpenAI client send a URL as is, and AI Endpoints cannot read the attendee's disk. |
| Quarkus Module 6 writes no MCP tool: the MCP server publishes the Module 5 LangChain4j `@Tool` (`ImageGenTools.generateImage`) | `quarkus-mcp-server` publishes LangChain4j `@Tool` methods by default (`quarkus.mcp.server.support-langchain4j-annotations`), so a second, MCP-specific `@Tool` would duplicate it — and with the same name the application fails to start (`Duplicate feature method found for generateImage`). That is also why its parameters use `@P(description = "…")` and never the `@P("…")` shorthand, although LangChain4j documents both as aliases: as of quarkus-langchain4j 1.13.4 / MCP server 2.1.0, the MCP server reads `@P.value()` as the parameter *name* (falling back to the Java name when it is absent) and reads the description from `description`, whereas Quarkus LangChain4j reads the description from `value()` only. With the shorthand, MCP clients see parameters named after their description sentence and the model fails its first tool calls (`Missing required argument: Prompt that explains the image`) before guessing the name. With `description =`, MCP clients get `prompt`/`negativePrompt` with descriptions; the cost is that Module 5's model sees those names without a description. If a later version reads `description` on the Quarkus LangChain4j side, nothing changes; if the MCP tool calls start failing again, go back to an MCP `@Tool`/`@ToolArg` and set `support-langchain4j-annotations=false`. |

Any automated snippet-vs-solution consistency check must carry these as explicit, commented exceptions — otherwise it reports them forever and gets switched off.

## Snippets: edit the YAML, never the generated file

`.vscode/` holds both, and both are committed:

| File | Status |
|---|---|
| `chatbot-snippets.yml`, `audio-snippets.yml` | **source — edit these** |
| `chatbot.code-snippets`, `audio-snippet.code-snippets` | **generated** by the maintainer's own tool |

Edit only the `.yml`, then **regenerate** the `.code-snippets` file with the command below. Never hand-edit the generated file to "keep them in sync", and never leave the `.yml` edited without regenerating — the two are committed together, so a stale generated file ships broken hints to attendees.

Run it from the repository root, after every `.yml` edit:

```bash
snippets generate \
  --input ./.vscode/chatbot-snippets.yml \
  --output ./.vscode/chatbot.code-snippets
```

For the audio module (out of scope by default, see below):

```bash
snippets generate \
  --input ./.vscode/audio-snippets.yml \
  --output ./.vscode/audio-snippet.code-snippets
```

`snippets` is an external binary on the maintainer's `PATH`, not vendored here. If it is missing, edit the `.yml` and say the generated file still needs regenerating — never hand-edit it instead.

Generation is deterministic and rewrites the file wholesale, so a snippet deleted from the YAML is pruned from the generated file too. Regenerating after a one-line YAML change produces a one-line diff; if the generated diff is larger than the YAML change warrants, something else moved — investigate rather than committing it. Both files belong in the same commit as the code change that motivated them.

## Scope

- **The audio module (`workshop/audio/`, `solutions/audio/`) is out of scope** unless explicitly asked for. Default work targets the chatbot modules only.
- `attendee-conf.json` holds a **real OVHcloud AI Endpoints token**. It is untracked and gitignored — keep it that way. Never read it out, print it, or paste its contents into a summary, a report, or a commit.
- **This repository is public, so every CI log is world-readable.** Treat anything a workflow prints as published. Concretely: keep `logRequests`/`logResponses` and `quarkus.langchain4j.openai.log-requests` at `false` for the model clients (the MCP transport's logs would be safe — they only carry local JSON-RPC, no credential — but the LangChain4j Module 6 script keeps them off too: the Spring AI server's keep-alives and the client's health checks printed over the `Enter your message:` prompt, and a rehearsal took the waiting script for a hang), never enable `quarkus.rest-client.logging.scope`, and never call `setup_env.sh` from a workflow: unlike `bin/set-env-variables.sh`, it echoes the token and dumps the config file. Pass secrets to `jq` through the environment rather than `--arg`, which would expose them in the process argv.
- `.claude/` is gitignored; this `CLAUDE.md` at the repo root is not.

## Commits

House style, from the existing history — **not** plain Conventional Commits:

```
type: emoji Subject in English, capitalized
```

Types in use: `feat`, `fix`, `doc`, `clean`. Common emoji: `⬆️` version upgrades · `🐛` bugfix · `📝`/`📚` docs · `🗃️` RAG data · `🖼️`/`🏞️` images and diagrams · `🐳` containers.

Rules:

- **One logical change per commit.** A version bump, its README updates and its snippet updates belong together; two different dependencies do not.
- **Never commit unasked.** Apply the edits, then present the ready-to-use commit message as text and stop. Commit only on the maintainer's explicit go-ahead — a "go commit", a "commit it", or an approval of the proposed message, in whichever language they are using. Their silence is not approval, and neither is having approved the previous commit.
- **The commit author is the maintainer's git account, alone.** Never add a `Co-authored-by` trailer for Claude, nor any "generated with" or 🤖 attribution line. The history has zero such trailers; keep it that way. This one has no exception, including when the commit was explicitly requested.
- `git push`, `git tag` and `git reset` are never run unasked either — and a go-ahead to commit is not a go-ahead to push.
- Work on a branch, never directly on `main`.

## Validating a change

One command, and it is the same one CI runs — keep it that way rather than growing a parallel set of manual steps:

```bash
bin/preflight.sh                 # 18 JBang scripts + the Quarkus and Spring AI modules
bin/preflight.sh --only jbang    # or --only quarkus | spring, to narrow down
bin/preflight.sh --verbose       # full build output instead of the failure excerpt
```

It needs **no AI Endpoints token**: the Quarkus and Spring configs are resolved with dummy values and nothing calls a model. It builds both the `workshop` skeletons and the `solutions`, uses `jbang build --fresh` so a stale cache cannot mask a break, and runs `mvn package` rather than `compile` because Quarkus augmentation happens at package time — that is where an incompatible extension surfaces. On the Spring AI side, `package` runs the `@SpringBootTest` `contextLoads` test of the solution, which plays the same role: a missing bean or an unresolvable property fails there. The skeleton only compiles: it cannot start before the attendee configures the connection (see the deliberate divergences). Keep every Spring AI bean free of model calls at startup (lazy RAG ingestion, lazy MCP client), or this test would need a token. Exit code 0 or 1, so it drops straight into CI.

`.github/workflows/preflight.yml` runs that same script on every push and pull request, on Java 25 (what the workshop requires and the Easylab CDE provides) and Java 26 (what the maintainer runs locally). **Put new checks in the script, never in the workflow** — the workflow only provides the toolchain, which is what keeps local and CI results from drifting apart.

When touching a run script's environment, `source bin/set-env-variables.sh` first — that is what the `run-*.sh` scripts do.

**MCP interop** (the Quarkus MCP server of Quarkus Module 6 ↔ the MCP clients: the LangChain4j track's Module 6 script and the Quarkus Module 6 client) is the one cross-component risk and is not yet in preflight. Whenever either side moves, start the Quarkus app and connect a client to list the tools: `modernProtocol = true` means the stateless `2026-07-28` protocol was negotiated, `false` means it fell back to the legacy handshake. Both are functional. The Spring AI Module 6 server is a third server: it serves `/mcp/` (`spring.ai.mcp.server.modern.mcp-endpoint`, not Spring's `/mcp` default) so that the shared `MCP_SERVER_URL` reaches it as well as the Quarkus one. Verified on 2026-11-30 against it: the Spring client and the JBang client negotiate `2026-07-28` (`server/discover`, no `initialize`) and produce an image; the Quarkus Module 6 client (pointed at it with `QUARKUS_LANGCHAIN4J_MCP_IMAGE_URL`) also produces an image, but logs one Vert.x `StringIndexOutOfBoundsException` from `QuarkusStreamableHttpMcpTransport.parseSseEvent` (quarkus-langchain4j 1.13.4): that parser expects `field: value` with a space, and the Spring server's `subscriptions/listen` stream sends a `:` keep-alive comment and `event:message`, both valid SSE. Only the tool-list-change subscription is affected; `tools/list` and `tools/call` answer in JSON. A Quarkus client bug, not a Spring one: re-check after a quarkus-langchain4j bump.

**A green preflight never proves the workshop works.** The exercises depend on the model answering, retrieving, remembering and calling tools, and no build checks any of that. That is what `bin/e2e.sh` is for:

```bash
bin/e2e.sh                    # chatbot + image + quarkus + mcp + spring
bin/e2e.sh --only chatbot     # or image | quarkus | mcp | spring
E2E_PORT=8090 bin/e2e.sh      # the applications listen on 8080 by default; use another port when it is taken
bin/e2e.sh --with-agentic     # also the agent loop and supervisor (slow, costly)
bin/e2e.sh --dry-run          # list what would run, call nothing
```

It needs a **real token** (it sources `bin/set-env-variables.sh` itself when `attendee-conf.json` is present) and it **costs tokens**, so it is not on the push path. `.github/workflows/e2e.yml` runs it weekly and on demand, off `workflow_dispatch` — use that before an event.

Its assertions are on side effects and on facts a model could not invent, never on phrasing, which is what makes them meaningful against a non-deterministic model:

| Check | Assertion | What a failure means |
|---|---|---|
| simple, streaming | non-empty answer after the `🤖` marker | often `max-completion-tokens` too low for a reasoning model |
| memory | the name from the first turn comes back in the second | chat memory is not wired |
| RAG | the answer quotes a fact read at run time from the indexed markdown — the talk subject (`Subject`/`Sujet` section), or a speaker or their company (`Speakers`/`Intervenants`, one per line or several separated by ` - `) — so the check follows the file when it is rewritten. The room is deliberately not a fact: "Room Hands-on labs" let a no-retrieval answer ("hands-on projects") pass | retrieval is not happening, or the file's headings were renamed (reported separately) |
| image, MCP | a file with real PNG/JPEG magic bytes appears on disk | the model did not call the tool |
| agent loop (`--with-agentic`) | an image on disk, and `Final score: N` in the answer | the image: `ImageGenerator` did not run; the score: the critic did not answer (Quarkus: the `critique` sequence, `ImageLoader` → `VisionCritic`; Spring AI: `VisionCritic`) |
| supervisor (`--with-agentic`) | an image on disk, and at least one critique line in the server log — Quarkus: an `agentName='critique` planner line; Spring AI: a `Supervisor calls critique` line of `SupervisorTools` (the answer is prose, so it is not asserted) | the supervisor did not call `generateImage`, or never called the critic — usually the `WORKFLOW` context, `maxAgentsInvocations` (Quarkus) or `spring.ai.tools.limits.max-total-tool-calls` (Spring AI) |

Assert on the *answer*, never on the size of the whole log: a log-size threshold sits inside the normal length variance of a short answer and flakes. When adding a check, prove it can fail — disable the feature it covers and confirm it goes red.

A red e2e is usually the service, not the code: check the model is still in the catalogue, the token is valid, and quota is left. Run `bin/preflight.sh` to rule the code out.

### Adding a check when the workshop grows

**A new JBang script in an existing track directory needs nothing.** `bin/preflight.sh` globs `*.java` in each of its `JBANG_DIRS`, so the compile check picks it up on the next run. Verify with `bin/preflight.sh --only jbang` and count the lines.

**A new directory or Maven module** does need wiring: add its path to `JBANG_DIRS`, `QUARKUS_DIRS` or `SPRING_DIRS` at the top of `bin/preflight.sh`. Each array lists the `workshop` and the `solutions` copy — add both, or the skeleton stops being checked.

**A new end-to-end check** goes in `bin/e2e.sh`, never in the workflow. Copy the nearest existing block and keep its shape:

```bash
run_script "MyNewChatbot" 180 "" "MyNewChatbot.java"
case $? in
  0) n=$(answer_chars "$LAST_LOG")
     if [ "$n" -gt 20 ]; then pass "answered ($n chars)"
     else fail "MyNewChatbot" "empty answer — check max-completion-tokens" "$LAST_LOG"; fi ;;
  3) ;;                                    # dry run: mandatory, see below
  *) fail "MyNewChatbot" "non-zero exit" "$LAST_LOG" ;;
esac
```

`run_script <label> <timeout-seconds> <stdin> <script>` runs the script from the LangChain4j solutions directory and sets `LAST_LOG`. Four things to get right:

1. **The `3)` branch is mandatory.** `run_script` returns 3 under `--dry-run`; without that branch the `*)` case fires and the dry run reports a failure that did not happen.
2. **Feed stdin for interactive scripts.** Pass `""` for a script that runs to completion (`SimpleChatbot`, `StreamingChatbot`, `MemoryChatbot`, `RAGChatbot`), `$'a prompt\nexit\n'` for a `Scanner` loop (`ImageGenerationChatbot`, `ImageGenerationMCPChatbot`), `$'a prompt\n'` for a single `IO.readln` (`ImageGeneratorAgent`, `ImageGeneratorSupervisor`). Never invoke `run-jbang.sh` from a check — it blocks on "Press any key".
3. **Assert on a side effect or an uninventable token, never on phrasing or log size.** For a script that generates an image, use the `check_image_producer` helper instead: it clears the file first and asserts real PNG/JPEG magic bytes, which is the only proof the model actually called the tool.
4. **Prove the check can fail** before committing it: disable the feature it covers — comment out `.contentRetriever(...)`, drop `.chatMemory(...)` — and confirm it goes red with a useful message. A check never seen failing is decoration.

**A new endpoint of the Quarkus and Spring AI applications** goes in `check_app_rest` (the `for e in simple streaming memory` loop for a plain answer) or `check_app_mcp`: both applications expose the same `/chatbot/*` endpoints and run these same functions, from `start_app <label> <dir> <command...>`, so a check added there covers both tracks — add the endpoint to both applications, or the other one goes red. Update `dry_run_app` too: the `--dry-run` listing is written out by hand and will otherwise under-report. A new group for `--only` needs three edits: the validation list in the argument parser, the block itself, and its `--dry-run` listing.

**Anything needing a token belongs in `e2e.sh`, never in `preflight.sh`** — preflight must stay runnable with no credential, since that is what lets CI run it on every push.

## Where versions live

| What | Where |
|---|---|
| LangChain4j (JBang) | `//DEPS` lines in each `*.java`. **Two version lines**: stable (`1.24.0`) for `langchain4j`/`langchain4j-open-ai`, beta (`1.24.0-beta34`) for `langchain4j-mcp`/`langchain4j-agentic`. The beta suffix increments independently and cannot be derived from the stable number. |
| Quarkus + Quarkus LangChain4j | `quarkus.platform.version` in both `pom.xml`. The platform BOM pins the `quarkus-langchain4j` version, which in turn pins `dev.langchain4j` — do **not** override those independently. |
| Quarkus MCP server | explicit `<version>` on `io.quarkiverse.mcp:quarkus-mcp-server-http` (solutions `pom.xml` + the `quarkus-NN-dep-mcp` snippet), bumped by hand. The platform does ship an `io.quarkus.platform:quarkus-mcp-server-bom` (2.0.4 in 3.40.1.2), but it is deliberately not imported: the explicit version stays ahead of it to get fixes the platform has not picked up yet (2.1.0, built on Quarkus 3.40.1.2: `server/discover` carries `serverInfo`, request-context fixes). Check that BOM before each bump and drop the explicit version once the platform catches up. |
| Spring Boot + Spring AI | the `spring-boot-starter-parent` version and the `spring-ai.version` property (which imports `spring-ai-bom`) in both Spring AI `pom.xml`. Spring AI 2.1 requires Spring Boot 4.2: bump them together, as the Spring AI release notes ask. The Spring Boot version is also quoted in the `:: Spring Boot ::` banner and the Spring Initializr command of `workshop/chatbot/java/java-spring-ai/README.md`. |
| Java | **25** is the minimum the workshop targets: `maven.compiler.release` in both Quarkus `pom.xml`, `java.version` in both Spring AI `pom.xml`, `//JAVA 25+` in every chatbot JBang script, and the READMEs' prerequisites. Keep these three in sync. The devcontainer image deliberately ships a **newer** JDK (`sdk install java 27…-tem` in `.devcontainer/Dockerfile`, `JavaSE-27` in `devcontainer.json`): the code still compiles at release 25 on it, so do not "align" the image back to 25. When bumping the image JDK, check that the pinned `redhat.java` extension supports it (its `java.configuration.runtimes` must accept the `JavaSE-NN` name). |

The chatbot scripts genuinely need 25, not just as a preference: `ImageGeneratorAgent` and `ImageGeneratorSupervisor` are compact source files (top-level `void main()`) and use `IO.println` (JEP 512, final in 25). `//JAVA 25+` is a JDK *selector*, not a hard gate — with it, JBang picks or downloads a 25+ JDK when the ambient one is older, which is what makes the scripts work on an attendee's Java 21 machine. An explicit `jbang --java 21` still overrides it. Use the `25+` form, never bare `//JAVA 25`, which pins to exactly 25 and would ignore a newer local JDK.

A version bump also touches: the `powered by Quarkus X.Y.Z` console output quoted in `workshop/chatbot/java/java-quarkus/README.md`, the agentic version notes in `workshop/chatbot/java/java-langchain4j/README.md`, and the `quarkus-NN-dep-mcp` dependency snippet. The LangChain4j track carries no dependency snippet: it declares versions in `//DEPS` only.

Past upgrade reports live in `docs/upgrades/` and record what was verified and what was not — read the most recent one before starting a new bump.

## Known pre-existing gaps

Not bugs to fix silently; raise them rather than assuming they are oversights:

- Since Quarkus 3.38, `Host` header validation is auto-enabled when the app binds to localhost. The documented `localhost:8080` flow is fine; the **Easylab CDE proxied path** (code-server) is the one to re-test.

## Language

**Everything committed to this repository is written in English** — code, identifiers, code comments, READMEs, documentation, snippet text, and commit messages. No exceptions: a French comment or README line is a defect, even in a file that is otherwise French-adjacent.

Conversation with the maintainer may be in **French or English**; follow whichever they use. That choice never leaks into the files.

## Style

- READMEs use the emoji-heavy headings the existing ones already use.
- READMEs teach in three escalating hint levels: *what concept + docs links* → *key annotations/methods* → *the VS Code snippet*. Keep that ladder when adding a step; the snippet is the last resort, never the first answer.
