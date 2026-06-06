#!/bin/bash
export DB_PASSWORD=localdev
docker compose up -d postgres
cd Backend/backend
./gradlew test
