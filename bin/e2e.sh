#!/usr/bin/env bash
#
# End-to-end checks against the real OVHcloud AI Endpoints.
#
# This is the only layer that exercises what actually breaks a workshop: the
# model answering, retrieving, remembering and calling tools. A green
# bin/preflight.sh proves the code compiles and boots; it proves nothing about
# model behaviour. This script is the replacement for finding out at rehearsal.
#
# It costs tokens and it talks to a live service, so it is NOT meant to run on
# every push. Run it before an event, or on a schedule.
#
# Assertions are on side effects and on tokens a model could not invent, never
# on phrasing:
#   - memory      the second answer must contain the name given in the first
#   - RAG         the answer must contain a fact present only in the indexed file
#   - tool call   an image file must appear on disk with real image bytes
# That keeps the checks meaningful while tolerating a non-deterministic model.
#
# Requires: a real token. Run `source bin/set-env-variables.sh` first, or let
# this script source it (it needs attendee-conf.json to be present).
#
# The audio module is out of scope, as everywhere else in this repository.
#
# Usage:
#   bin/e2e.sh                     # chatbot + image + quarkus + mcp + spring
#   bin/e2e.sh --only chatbot      # simple, streaming, memory, rag
#   bin/e2e.sh --only image        # image generation via tool calling
#   bin/e2e.sh --only quarkus      # the Quarkus REST endpoints
#   bin/e2e.sh --only mcp          # Quarkus MCP server + Quarkus and JBang MCP clients
#   bin/e2e.sh --only spring       # the Spring AI REST endpoints, its MCP server + Spring and JBang MCP clients
#   bin/e2e.sh --with-agentic      # also the agent loop and supervisor (slow, costly)
#   bin/e2e.sh --dry-run           # list what would run, call nothing
#   bin/e2e.sh --verbose           # show each script's output
#
# The Quarkus and Spring AI applications listen on port 8080, one after the
# other; set E2E_PORT to use another port, for example when 8080 is taken.
#
# Exit code: 0 if every check passed, 1 otherwise.

set -uo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

L4J_DIR="solutions/chatbot/java/java-langchain4j"
QK_DIR="solutions/chatbot/java/java-quarkus"
SP_DIR="solutions/chatbot/java/java-spring-ai"
PORT="${E2E_PORT:-8080}"
BASE_URL="http://localhost:$PORT"

ONLY="all"
WITH_AGENTIC=0
DRY_RUN=0
VERBOSE=0

while [ $# -gt 0 ]; do
  case "$1" in
    --only)
      shift
      [ $# -gt 0 ] || { echo "--only needs a value" >&2; exit 2; }
      case "$1" in
        chatbot|image|quarkus|mcp|spring) ONLY="$1" ;;
        *) echo "--only accepts chatbot | image | quarkus | mcp | spring, got '$1'" >&2; exit 2 ;;
      esac
      ;;
    --with-agentic) WITH_AGENTIC=1 ;;
    --dry-run) DRY_RUN=1 ;;
    --verbose|-v) VERBOSE=1 ;;
    --help|-h)
      awk 'NR==1 {next} /^#/ {sub(/^# ?/, ""); print; next} {exit}' "${BASH_SOURCE[0]}"
      exit 0 ;;
    *) echo "unknown option: $1 (try --help)" >&2; exit 2 ;;
  esac
  shift
done

if [ -t 1 ]; then
  C_OK=$'\033[32m'; C_KO=$'\033[31m'; C_WARN=$'\033[33m'; C_DIM=$'\033[2m'; C_B=$'\033[1m'; C_0=$'\033[0m'
else
  C_OK=""; C_KO=""; C_WARN=""; C_DIM=""; C_B=""; C_0=""
fi

PASSED=0; FAILED=0; SKIPPED=0
FAILED_NAMES=()
LOG_DIR="$(mktemp -d)"
SERVER_PID=""

cleanup() {
  if [ -n "$SERVER_PID" ]; then
    kill "$SERVER_PID" 2>/dev/null
    for _ in $(seq 1 20); do
      kill -0 "$SERVER_PID" 2>/dev/null || break
      perl -e 'select undef, undef, undef, 0.5'
    done
    kill -9 "$SERVER_PID" 2>/dev/null
  fi
  rm -rf "$LOG_DIR"
}
trap cleanup EXIT

# `timeout` is GNU coreutils and is absent from a stock macOS. Perl ships on
# both macOS and the CI runners, so use it for a portable wall-clock limit.
with_timeout() {
  local secs="$1"; shift
  perl -e 'my $s = shift; alarm $s; exec @ARGV or exit 127;' "$secs" "$@"
}

# Number of non-whitespace characters the model actually answered.
#
# The scripts print "💬: <question>" then "🤖: <answer>", so the answer is
# everything after the robot marker. Counting that, rather than the size of the
# whole log, is what makes the check meaningful: an empty answer is the symptom
# of too low a max-completion-tokens on a reasoning model, and a log-size
# threshold would sit inside the normal length variance of a short answer and
# flake.
answer_chars() {
  sed -n '/🤖/,$p' "$1" | sed '1s/.*🤖[: ]*//' | tr -d '[:space:]' | wc -c | tr -d ' '
}

# Whether the model's answer quotes a fact read from the indexed RAG document.
#
# The facts are extracted from the markdown at run time, so the check follows
# the document when it is rewritten for another event or language: the talk
# subject (section "Subject" / "Sujet"), each speaker's full name, surname and
# company (section "Speakers" / "Intervenants", one per line or several on a
# line separated by " - ", "," or ";"). A model cannot invent those, so one of
# them in the answer proves retrieval happened. The room is deliberately not a
# fact: a room name can be a common phrase ("Hands-on labs") that the model
# writes without the document, which made the check pass with retrieval off. Only the answer (after the robot marker) is searched, and
# both sides are compared case-insensitively with punctuation and emoji folded
# to spaces, so "Subject: Title" and "**Subject – Title**" both match.
#
# Prints the matched fact and returns 0; returns 1 when no fact is in the
# answer, 2 when the document yields no fact at all (headings renamed).
rag_facts_in_answer() {
  perl -CSD -e '
    use strict; use warnings; use utf8; use feature "fc";
    my ($doc, $log) = @ARGV;
    sub norm { my $s = fc(shift); $s =~ s/[^\p{L}\p{N}]+/ /g; $s =~ s/^ | $//g; return $s }
    open my $d, "<", $doc or exit 2;
    my (@facts, $section);
    while (my $line = <$d>) {
      chomp $line;
      if ($line =~ /^#+\s*(.+?)\s*$/) { $section = fc($1); next }
      next unless $line =~ /\S/;
      next unless defined $section;
      if ($section =~ /^(subject|sujet)\b/) {
        (my $subject = $line) =~ s/^[^\p{L}\p{N}]+|[^\p{L}\p{N}?!.]+$//g;
        push @facts, $subject if length $subject >= 10;
      } elsif ($section =~ /^(speakers?|intervenant|orateur|speakeur)/) {
        for my $speaker (split /\s+[-–]\s+|\s*[,;]\s*/, $line) {
          my ($name, $company) = $speaker =~ /^\s*[-*]?\s*([^(]+?)\s*(?:\(([^)]+)\))?\s*$/ or next;
          push @facts, $name;
          push @facts, (split /\s+/, $name)[-1] if $name =~ /\s/;
          push @facts, $company if defined $company;
        }
      }
    }
    exit 2 unless @facts;
    open my $l, "<", $log or exit 1;
    my $text = do { local $/; <$l> };
    $text =~ s/^.*?🤖//s or exit 1;
    my $answer = " " . norm($text) . " ";
    for my $fact (@facts) {
      my $f = norm($fact);
      next if length $f < 3;
      if (index($answer, " $f ") >= 0) { print "$fact\n"; exit 0 }
    }
    exit 1;
  ' "$1" "$2"
}

# An image is asserted by its magic bytes rather than its extension: Stable
# Diffusion XL returns PNG even though the workshop names the file .jpeg.
is_image() {
  local f="$1"
  [ -f "$f" ] || return 1
  [ "$(wc -c <"$f" | tr -d ' ')" -gt 1000 ] || return 1
  local magic
  magic="$(xxd -l 4 -p "$f" 2>/dev/null)"
  case "$magic" in
    89504e47*) return 0 ;;  # PNG
    ffd8ff*)   return 0 ;;  # JPEG
    *) return 1 ;;
  esac
}

fail() {
  local name="$1" why="$2" log="${3:-}"
  printf '%sFAILED%s  %s\n' "$C_KO" "$C_0" "$why"
  FAILED=$((FAILED + 1)); FAILED_NAMES+=("$name — $why")
  if [ -n "$log" ] && [ -f "$log" ]; then
    echo "$C_DIM"
    # The root cause is the exception line, which sits above the stack trace and
    # would be cut off by a plain tail.
    grep -m3 -oE '[A-Za-z.]*(Exception|Error)[^	]*' "$log" | sed 's/^/      cause: /'
    tail -8 "$log" | sed 's/^/      /'
    echo "$C_0"
  fi
}

pass() { printf '%sOK%s  %s\n' "$C_OK" "$C_0" "${1:-}"; PASSED=$((PASSED + 1)); }

announce() { printf '  %-34s ' "$1"; }

# ---------------------------------------------------------------- environment

if [ "$DRY_RUN" -eq 0 ]; then
  if [ -z "${OVH_AI_ENDPOINTS_ACCESS_TOKEN:-}" ]; then
    if [ -f "bin/set-env-variables.sh" ] && [ -f "attendee-conf.json" ]; then
      # shellcheck disable=SC1091
      source bin/set-env-variables.sh >/dev/null 2>&1
    fi
  fi
  if [ -z "${OVH_AI_ENDPOINTS_ACCESS_TOKEN:-}" ]; then
    echo "${C_KO}No OVH_AI_ENDPOINTS_ACCESS_TOKEN.${C_0}" >&2
    echo "  Run 'source bin/set-env-variables.sh' first, or set the variable" >&2
    echo "  (in CI: from a repository secret). This script needs a real token." >&2
    exit 2
  fi
fi

echo "${C_B}End-to-end — ai-as-lib-workshop${C_0}"
echo "${C_DIM}model: ${OVH_AI_ENDPOINTS_MODEL_NAME:-<unset>}${C_0}"
echo "${C_DIM}these checks call a live service and consume tokens${C_0}"
[ "$DRY_RUN" -eq 1 ] && echo "${C_WARN}dry run — nothing will be called${C_0}"
echo

# Adding a check — copy the nearest block and keep its shape:
#
#   run_script "MyNewChatbot" 180 "" "MyNewChatbot.java"
#   case $? in
#     0) n=$(answer_chars "$LAST_LOG")
#        if [ "$n" -gt 20 ]; then pass "answered ($n chars)"
#        else fail "MyNewChatbot" "empty answer" "$LAST_LOG"; fi ;;
#     3) ;;
#     *) fail "MyNewChatbot" "non-zero exit" "$LAST_LOG" ;;
#   esac
#
# run_script <label> <timeout-seconds> <stdin> <script> runs the script from
# $L4J_DIR and sets LAST_LOG. Four things to get right:
#
#   1. The "3)" branch is mandatory: run_script returns 3 under --dry-run, and
#      without it the "*)" case reports a failure that never happened.
#   2. stdin depends on how the script reads input: "" for one that runs to
#      completion, $'a prompt\nexit\n' for a Scanner loop, $'a prompt\n' for a
#      single IO.readln. Never call run-jbang.sh from a check — it blocks on
#      "Press any key".
#   3. Assert a side effect or a token the model could not invent, never
#      phrasing and never log size. For an image-producing script use
#      check_image_producer, which clears the file first and asserts real image
#      magic bytes — the only proof the tool was really called.
#   4. Prove the check can fail before committing it: disable the feature it
#      covers (comment out .contentRetriever(...), drop .chatMemory(...)) and
#      confirm it goes red with a useful message.
#
# A new --only group needs three edits: the validation list in the argument
# parser, the block itself, and the --dry-run listing inside that block, which
# is written by hand and will otherwise under-report.
#
run_script() {          # run_script <label> <timeout> <stdin> <script>
  local label="$1" secs="$2" input="$3" script="$4"
  local log="$LOG_DIR/$(echo "$label" | tr -cd '[:alnum:]').log"
  announce "$label"
  if [ "$DRY_RUN" -eq 1 ]; then printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1)); return 3; fi
  ( cd "$L4J_DIR" && printf '%s' "$input" | with_timeout "$secs" jbang "$script" ) >"$log" 2>&1
  local rc=$?
  LAST_LOG="$log"
  [ "$VERBOSE" -eq 1 ] && sed 's/^/      /' "$log"
  return $rc
}

# ------------------------------------------------------------------- chatbot

if [ "$ONLY" = "all" ] || [ "$ONLY" = "chatbot" ]; then
  echo "${C_B}Chatbot${C_0} ${C_DIM}(model answers, memory, retrieval)${C_0}"

  run_script "SimpleChatbot" 180 "" "SimpleChatbot.java"
  case $? in
    0) n=$(answer_chars "$LAST_LOG")
       if [ "$n" -gt 20 ]; then pass "answered ($n chars)"
       else fail "SimpleChatbot" "empty answer — check max-completion-tokens for a reasoning model" "$LAST_LOG"; fi ;;
    3) ;;
    *) fail "SimpleChatbot" "non-zero exit" "$LAST_LOG" ;;
  esac

  run_script "StreamingChatbot" 180 "" "StreamingChatbot.java"
  case $? in
    0) n=$(answer_chars "$LAST_LOG")
       if [ "$n" -gt 20 ]; then pass "streamed ($n chars)"
       else fail "StreamingChatbot" "empty answer — check max-completion-tokens for a reasoning model" "$LAST_LOG"; fi ;;
    3) ;;
    *) fail "StreamingChatbot" "non-zero exit" "$LAST_LOG" ;;
  esac

  # The script says "My name is Stéphane." then asks the model to recall it.
  # The name coming back is the assertion: without memory it cannot.
  run_script "MemoryChatbot" 180 "" "MemoryChatbot.java"
  case $? in
    0) if grep -qi "st.phane" "$LAST_LOG"; then pass "recalled the name"
       else fail "MemoryChatbot" "the name was not recalled — memory may be broken" "$LAST_LOG"; fi ;;
    3) ;;
    *) fail "MemoryChatbot" "non-zero exit" "$LAST_LOG" ;;
  esac

  # The expected facts are read from the indexed document itself (subject,
  # speakers), so the check survives a rewrite of that document.
  RAG_DOC="$L4J_DIR/resources/rag-files/conference-information-talk-01.md"
  run_script "RAGChatbot" 240 "" "RAGChatbot.java"
  case $? in
    0) fact="$(rag_facts_in_answer "$RAG_DOC" "$LAST_LOG")"
       case $? in
         0) pass "answered from the indexed document (\"$fact\")" ;;
         2) fail "RAGChatbot" "no subject or speaker found in $RAG_DOC — check its headings" ;;
         *) fail "RAGChatbot" "no fact from the RAG file in the answer — retrieval may be broken" "$LAST_LOG" ;;
       esac ;;
    3) ;;
    *) fail "RAGChatbot" "non-zero exit" "$LAST_LOG" ;;
  esac
  echo
fi

# --------------------------------------------------------------------- image

# A real image file on disk is the proof that the model called the tool.
check_image_producer() {   # check_image_producer <label> <timeout> <stdin> <script>
  local label="$1" secs="$2" input="$3" script="$4"
  local img="$L4J_DIR/generated-image.jpeg"
  [ "$DRY_RUN" -eq 0 ] && rm -f "$img"
  run_script "$label" "$secs" "$input" "$script"
  case $? in
    3) return ;;
    0|124|142)
       if is_image "$img"; then pass "image generated ($(wc -c <"$img" | tr -d ' ') bytes)"
       else fail "$label" "no valid image produced — the tool was probably not called" "$LAST_LOG"; fi ;;
    *) fail "$label" "non-zero exit" "$LAST_LOG" ;;
  esac
}

if [ "$ONLY" = "all" ] || [ "$ONLY" = "image" ]; then
  echo "${C_B}Image generation${C_0} ${C_DIM}(tool calling — asserts real image bytes)${C_0}"
  check_image_producer "ImageGenerationChatbot" 420 $'a red bicycle on a beach\nexit\n' "ImageGenerationChatbot.java"
  if [ "$WITH_AGENTIC" -eq 1 ]; then
    check_image_producer "ImageGeneratorAgent" 900 $'a red bicycle on a beach\n' "ImageGeneratorAgent.java"
    check_image_producer "ImageGeneratorSupervisor" 900 $'a red bicycle on a beach\n' "ImageGeneratorSupervisor.java"
  else
    announce "ImageGeneratorAgent"; printf '%sskipped (--with-agentic)%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
    announce "ImageGeneratorSupervisor"; printf '%sskipped (--with-agentic)%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
  fi
  echo
fi

# ----------------------------------------------------- applications (REST + MCP)

# The Quarkus and Spring AI applications expose the same /chatbot endpoints and
# the same MCP tool, so one set of functions checks both. Each application runs
# from its solutions directory, where its tools write generated-image.jpeg.

SERVER_LOG=""

# start_app <label> <dir> <command...>: builds the application, starts it in
# the background and waits for /hello.
start_app() {
  local label="$1" dir="$2"; shift 2
  local log="$LOG_DIR/$label-server.log"
  SERVER_LOG="$log"
  # A server already on the port is not ours and its configuration is unknown:
  # it may hold a dummy token from a preflight run, which would make these
  # checks report a tool-call failure that is really a stale process.
  if curl -sf -o /dev/null "$BASE_URL/hello" 2>/dev/null; then
    echo "${C_KO}Something is already listening on port $PORT.${C_0}"
    echo "  These checks must own the server: stop it first, or set E2E_PORT."
    return 1
  fi
  ( cd "$dir" && mvn -B -q clean package -DskipTests ) >"$LOG_DIR/$label-build.log" 2>&1 || {
    echo "${C_KO}$label build failed — run bin/preflight.sh first${C_0}"
    tail -10 "$LOG_DIR/$label-build.log" | sed 's/^/      /'
    return 1
  }
  # exec, so $! is the JVM itself: without it $! is the subshell and the kill
  # in stop_app leaves an orphaned server holding the port.
  ( cd "$dir" && exec "$@" ) >"$log" 2>&1 &
  SERVER_PID=$!
  local i
  for i in $(seq 1 60); do
    curl -sf -o /dev/null "$BASE_URL/hello" 2>/dev/null && return 0
    kill -0 "$SERVER_PID" 2>/dev/null || { echo "${C_KO}server died${C_0}"; tail -10 "$log" | sed 's/^/      /'; return 1; }
    perl -e 'select undef, undef, undef, 1'
  done
  echo "${C_KO}server did not come up${C_0}"; tail -10 "$log" | sed 's/^/      /'; return 1
}

# Waits for the JVM to actually be gone. Without this, two runs back to back
# race: the second one sees the port still held by the first one shutting down
# and refuses to start.
stop_app() {
  [ -n "$SERVER_PID" ] || return 0
  kill "$SERVER_PID" 2>/dev/null
  local i
  for i in $(seq 1 20); do
    kill -0 "$SERVER_PID" 2>/dev/null || { SERVER_PID=""; return 0; }
    perl -e 'select undef, undef, undef, 0.5'
  done
  kill -9 "$SERVER_PID" 2>/dev/null
  SERVER_PID=""
}

# dry_run_app <with-rest> <with-mcp>: the hand-written listing of the checks
# below, for --dry-run.
dry_run_app() {
  local e
  if [ "$1" -eq 1 ]; then
    for e in simple streaming memory rag image; do announce "POST /chatbot/$e"; printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1)); done
    if [ "$WITH_AGENTIC" -eq 1 ]; then
      announce "POST /chatbot/agent"; printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
      announce "POST /chatbot/supervisor"; printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
    fi
  fi
  if [ "$2" -eq 1 ]; then
    announce "POST /chatbot/mcp"; printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
    announce "ImageGenerationMCPChatbot"; printf '%swould run%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
  fi
}

# check_app_rest <dir> <rag-document> <critique-log-pattern>: the REST
# endpoints of the running application. The pattern is the server log line
# that proves the supervisor called the critic.
check_app_rest() {
  local dir="$1" rag_doc="$2" critique_pattern="$3"
  local e body code img fact score critiques
  for e in simple streaming memory; do
    announce "POST /chatbot/$e"
    body="$LOG_DIR/ep-$e.txt"
    code=$(with_timeout 180 curl -s -o "$body" -w '%{http_code}' -X POST \
             "$BASE_URL/chatbot/$e" \
             -H 'Content-Type: text/plain' \
             -d 'What is the capital of France?')
    if [ "$code" != "200" ]; then fail "POST /chatbot/$e" "HTTP $code" "$body"
    elif [ "$(wc -c <"$body" | tr -d ' ')" -lt 20 ]; then fail "POST /chatbot/$e" "empty answer (check max-completion-tokens for a reasoning model)" "$body"
    else pass "HTTP 200, $(wc -c <"$body" | tr -d ' ') bytes"; fi
  done

  # RAG: the same uninventable-fact assertion as RAGChatbot, read from the
  # document the application indexes. The robot marker is prepended because
  # rag_facts_in_answer only searches what follows it.
  announce "POST /chatbot/rag"
  body="$LOG_DIR/ep-rag.txt"
  code=$(with_timeout 240 curl -s -o "$body.raw" -w '%{http_code}' -X POST \
           "$BASE_URL/chatbot/rag" \
           -H 'Content-Type: text/plain' \
           -d 'What is SnowCamp 2027 program?')
  { echo "🤖"; cat "$body.raw" 2>/dev/null; } > "$body"
  if [ "$code" != "200" ]; then fail "POST /chatbot/rag" "HTTP $code" "$body"
  else
    fact="$(rag_facts_in_answer "$rag_doc" "$body")"
    case $? in
      0) pass "answered from the indexed document (\"$fact\")" ;;
      2) fail "POST /chatbot/rag" "no subject or speaker found in $rag_doc — check its headings" ;;
      *) fail "POST /chatbot/rag" "no fact from the RAG file in the answer — retrieval may be broken" "$body" ;;
    esac
  fi

  # Function calling: the image on disk is the proof the model called the
  # local tool (the application runs from $dir, where the tool writes).
  announce "POST /chatbot/image"
  img="$dir/generated-image.jpeg"
  rm -f "$img"
  body="$LOG_DIR/ep-image.txt"
  code=$(with_timeout 420 curl -s -o "$body" -w '%{http_code}' -X POST \
           "$BASE_URL/chatbot/image" \
           -H 'Content-Type: text/plain' \
           -d 'a red bicycle on a beach')
  if [ "$code" != "200" ]; then fail "POST /chatbot/image" "HTTP $code" "$body"
  elif is_image "$img"; then pass "tool call produced an image"
  else fail "POST /chatbot/image" "no image — the model did not call the tool" "$body"; fi

  if [ "$WITH_AGENTIC" -eq 1 ]; then
    # Agent loop: the image on disk proves the ImageGenerator agent ran, and a
    # numeric score in the answer proves the VisionCritic answered with a
    # Critique the exit condition could read.
    announce "POST /chatbot/agent"
    rm -f "$img"
    body="$LOG_DIR/ep-agent.txt"
    code=$(with_timeout 900 curl -s -o "$body" -w '%{http_code}' -X POST \
             "$BASE_URL/chatbot/agent" \
             -H 'Content-Type: text/plain' \
             -d 'a red bicycle on a beach')
    if [ "$code" != "200" ]; then fail "POST /chatbot/agent" "HTTP $code" "$body"
    elif ! is_image "$img"; then fail "POST /chatbot/agent" "no image — the ImageGenerator agent did not run" "$body"
    elif score=$(grep -oE 'Final score: [0-9.]+' "$body"); then pass "agent loop produced an image (${score#Final })"
    else fail "POST /chatbot/agent" "no critic score in the answer — the VisionCritic did not answer" "$body"; fi

    # Supervisor: the answer is prose written by the model, so assert on side
    # effects instead — the image on disk proves the supervisor called
    # generateImage, and the critique log lines prove it then called the critic.
    announce "POST /chatbot/supervisor"
    rm -f "$img"
    body="$LOG_DIR/ep-supervisor.txt"
    code=$(with_timeout 900 curl -s -o "$body" -w '%{http_code}' -X POST \
             "$BASE_URL/chatbot/supervisor" \
             -H 'Content-Type: text/plain' \
             -d 'a red bicycle on a beach')
    critiques=$(grep -c "$critique_pattern" "$SERVER_LOG")
    if [ "$code" != "200" ]; then fail "POST /chatbot/supervisor" "HTTP $code" "$body"
    elif ! is_image "$img"; then fail "POST /chatbot/supervisor" "no image — the supervisor did not call generateImage" "$body"
    elif [ "$critiques" -gt 0 ]; then pass "supervisor produced an image ($critiques critique call(s))"
    else fail "POST /chatbot/supervisor" "no critique call in the server log — the supervisor never called the critic" "$body"; fi
  else
    announce "POST /chatbot/agent"; printf '%sskipped (--with-agentic)%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
    announce "POST /chatbot/supervisor"; printf '%sskipped (--with-agentic)%s\n' "$C_DIM" "$C_0"; SKIPPED=$((SKIPPED+1))
  fi
}

# check_app_mcp <dir>: the MCP client of the application, then the JBang MCP
# client, both against the MCP server of the running application. The image
# on disk, in $dir where the tool runs, is the proof the call went through the
# protocol.
check_app_mcp() {
  local dir="$1" img="$1/generated-image.jpeg" body code rc
  announce "POST /chatbot/mcp"
  rm -f "$img"
  body="$LOG_DIR/ep-mcp.txt"
  code=$(with_timeout 420 curl -s -o "$body" -w '%{http_code}' -X POST \
           "$BASE_URL/chatbot/mcp" \
           -H 'Content-Type: text/plain' \
           -d 'a red bicycle on a beach')
  if [ "$code" != "200" ]; then fail "POST /chatbot/mcp" "HTTP $code" "$body"
  elif is_image "$img"; then pass "MCP client tool call produced an image"
  else fail "POST /chatbot/mcp" "no image via the application's MCP client — check its tools and the client URL" "$body"; fi

  # Exercises the full chain: JBang MCP client -> MCP server -> tool -> Stable
  # Diffusion.
  rm -f "$img"
  export MCP_SERVER_URL="$BASE_URL/mcp/"
  run_script "ImageGenerationMCPChatbot" 420 $'a red bicycle on a beach\nexit\n' "ImageGenerationMCPChatbot.java"
  rc=$?
  if [ $rc -ne 3 ]; then
    if is_image "$img"; then pass "MCP tool call produced an image"
    else fail "ImageGenerationMCPChatbot" "no image via MCP — protocol or tool call failed" "$LAST_LOG"; fi
  fi
}

# --------------------------------------------------------- quarkus + mcp server

if [ "$ONLY" = "all" ] || [ "$ONLY" = "quarkus" ] || [ "$ONLY" = "mcp" ]; then
  echo "${C_B}Quarkus${C_0} ${C_DIM}(REST endpoints and MCP server, live model)${C_0}"
  with_rest=1; with_mcp=1
  [ "$ONLY" = "mcp" ] && with_rest=0
  [ "$ONLY" = "quarkus" ] && with_mcp=0
  if [ "$DRY_RUN" -eq 1 ]; then
    dry_run_app "$with_rest" "$with_mcp"
    echo
  elif export QUARKUS_HTTP_PORT="$PORT" && start_app quarkus "$QK_DIR" java -jar target/quarkus-app/quarkus-run.jar; then
    [ "$with_rest" -eq 1 ] && check_app_rest "$QK_DIR" "$QK_DIR/src/main/resources/rag/conference-information-talk-01.md" "agentName='critique"
    [ "$with_mcp" -eq 1 ] && check_app_mcp "$QK_DIR"
    stop_app
    echo
  else
    fail "Quarkus" "could not start the application"
    echo
  fi
fi

# ------------------------------------------------------ spring ai + mcp server

if [ "$ONLY" = "all" ] || [ "$ONLY" = "spring" ]; then
  echo "${C_B}Spring AI${C_0} ${C_DIM}(REST endpoints and MCP server, live model)${C_0}"
  if [ "$DRY_RUN" -eq 1 ]; then
    dry_run_app 1 1
    echo
  elif start_app spring "$SP_DIR" java -jar target/java-spring-ai-1.0.0-SNAPSHOT.jar --server.port="$PORT"; then
    check_app_rest "$SP_DIR" "$SP_DIR/src/main/resources/rag/conference-information-talk-01.md" "Supervisor calls critique"
    check_app_mcp "$SP_DIR"
    stop_app
    echo
  else
    fail "Spring AI" "could not start the application"
    echo
  fi
fi

# -------------------------------------------------------------------- summary

TOTAL=$((PASSED + FAILED))
if [ "$DRY_RUN" -eq 1 ]; then
  echo "${C_DIM}$SKIPPED check(s) would run.${C_0}"; exit 0
fi
if [ "$TOTAL" -eq 0 ]; then
  echo "${C_KO}Nothing ran — check --only${C_0}"; exit 2
fi
if [ "$FAILED" -eq 0 ]; then
  echo "${C_OK}${C_B}All $PASSED end-to-end checks passed.${C_0}"
  [ "$SKIPPED" -gt 0 ] && echo "${C_DIM}$SKIPPED skipped.${C_0}"
  exit 0
fi
echo "${C_KO}${C_B}$FAILED of $TOTAL end-to-end checks failed:${C_0}"
for n in "${FAILED_NAMES[@]}"; do echo "  ${C_KO}- $n${C_0}"; done
echo
echo "A failure here is usually the model or the endpoint, not the code: check"
echo "the model name in bin/set-env-variables.sh is still in the catalogue, the"
echo "token is valid, and quota is left. Run bin/preflight.sh to rule out code."
exit 1
