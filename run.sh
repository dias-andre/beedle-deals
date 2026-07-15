#!/bin/sh

if [ -f ".env" ]; then
  set -a
  . ./.env
  set +a
  ./mvnw spring-boot:run
else
  echo "File '.env' not found!"
  exit 1
fi
