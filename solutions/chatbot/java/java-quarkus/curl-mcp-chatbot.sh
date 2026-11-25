#!/bin/bash

clear

# Test deployed application
echo "💬: A fox reading a map, in a misty forest"
echo "🤖: "

curl  -N http://localhost:8080/chatbot/mcp \
      -X POST -d 'A fox reading a map, in a misty forest' \
      -H 'Content-Type: text/plain'

echo ""
echo "🖼️  See the generated-image.jpeg file"
