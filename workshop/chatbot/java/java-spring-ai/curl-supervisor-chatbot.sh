#!/bin/bash

clear

# Test deployed application
echo "💬: A red bicycle on a beach at sunset"
echo "🤖: (the supervisor can take a few minutes, follow its decisions in the application logs)"

curl  -N http://localhost:8080/chatbot/supervisor \
      -X POST -d 'A red bicycle on a beach at sunset' \
      -H 'Content-Type: text/plain'

echo ""
echo "🖼️  See the generated-image.jpeg file"
