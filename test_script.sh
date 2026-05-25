#!/bin/bash
cd Backend/backend
./gradlew build -x test
./gradlew check -x test
