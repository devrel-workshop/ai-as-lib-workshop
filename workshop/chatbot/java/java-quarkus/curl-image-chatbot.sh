#!/bin/bash

clear

# Test deployed application
echo "💬: A cat wearing a wizard hat, in a library"
echo "🤖: "

curl  -N http://localhost:8080/chatbot/image \
      -X POST -d 'A cat wearing a wizard hat, in a library' \
      -H 'Content-Type: text/plain'

echo ""
echo "🖼️  See the generated-image.jpeg file"
