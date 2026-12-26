#!/bin/sh
# Usage: ./run.sh        runs the API
#        ./run.sh dev    runs the API and the admin panel with live reload (http://localhost:5173)

if [ ! -f ".env" ]; then
  echo "File '.env' not found!"
  exit 1
fi

if [ "$1" = "dev" ]; then
  (cd frontend && npm install) || exit 1
  (cd frontend && exec npm run dev) &
  panel=$!
  trap 'kill "$panel" 2>/dev/null' EXIT
  trap 'exit 130' INT TERM
fi

set -a
. ./.env
set +a
./mvnw spring-boot:run
