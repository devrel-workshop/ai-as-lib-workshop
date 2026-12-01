#!/bin/bash

clear

# Test deployed application
echo "💬: Can you tell me what OVHcloud is and what kind of products it offers?"
echo "🤖: "

curl  -N http://localhost:8080/chatbot/streaming \
      -X POST -d 'Can you tell me what OVHcloud is and what kind of products it offers?' \
      -H 'Content-Type: text/plain'