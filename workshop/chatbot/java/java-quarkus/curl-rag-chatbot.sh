#!/bin/bash

clear

# Test deployed application
echo "💬: What is SnowCamp 2027 program?"
echo "🤖: "

curl  -N http://localhost:8080/chatbot/rag \
      -X POST -d 'What is SnowCamp 2027 program?' \
      -H 'Content-Type: text/plain'
