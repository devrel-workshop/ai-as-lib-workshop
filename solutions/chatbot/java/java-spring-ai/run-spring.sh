#!/bin/bash

# 🛠️ Configurations 🛠️
source ../../../../bin/set-env-variables.sh

# Run the Spring Boot application
echo "🌱 Running the Spring Boot application 🌱"
echo ""
read -n 1 -p "Press any key to continue"
echo ""

mvn spring-boot:run
