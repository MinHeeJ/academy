#!/usr/bin/env bash
set -euo pipefail

docker compose -f infra/docker-compose.yml config >/tmp/academy-compose.yml
docker compose -f infra/docker-compose.yml up -d --build
curl -fsS http://127.0.0.1:19080/api/health
curl -fsS http://127.0.0.1:19000/ >/dev/null
docker compose -f infra/docker-compose.yml exec -T backend java -version >/dev/null
docker compose -f infra/docker-compose.yml down
