#!/bin/bash

clear

# Test deployed application
echo "💬: What is J-Fall 2026 program?"
echo "🤖: "

curl  -N http://localhost:8080/chatbot/rag \
      -X POST -d 'What is J-Fall 2026 program?' \
      -H 'Content-Type: text/plain'
