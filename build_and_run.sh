#!/bin/sh
# Builds the dashboard if needed, and opens it.
cd "$(dirname "$0")" && exec ./gradlew run
