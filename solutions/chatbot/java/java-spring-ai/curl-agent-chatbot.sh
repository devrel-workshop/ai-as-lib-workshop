#!/bin/bash

clear

# Test deployed application
echo "💬: A lighthouse on a cliff during a storm, at night"
echo "🤖: (the agent loop can take a few minutes, follow the iterations in the application logs)"

curl  -N http://localhost:8080/chatbot/agent \
      -X POST -d 'A lighthouse on a cliff during a storm, at night' \
      -H 'Content-Type: text/plain'

echo ""
echo "🖼️  See the generated-image.jpeg file"
