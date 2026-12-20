#!/bin/sh
# Tests with each C library: glibc (a recent and an older version) and musl; on both architectures.
# Discard each build output with its container, preserving host builds.
export FFMC_ISOLATE_TARGET=1
set -e
for platform in linux/arm64 linux/amd64; do
  PLATFORM=$platform sh ./docker.maven.sh 3-eclipse-temurin-25 clean verify        # glibc, recent (Ubuntu)
  PLATFORM=$platform sh ./docker.maven.sh 3-amazoncorretto-25 clean verify         # glibc, older (Amazon Linux)
  PLATFORM=$platform sh ./docker.maven.sh 3-eclipse-temurin-25-alpine clean verify # musl
done
