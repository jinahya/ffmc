#!/bin/sh
# Runs Maven in an official Maven image; the image's C library (glibc, or musl for -alpine) is the one the bindings
# link to. Set PLATFORM (e.g. linux/amd64, linux/arm64) to choose the architecture; emulated if not the host's.
if [ $# -lt 2 ]; then
  echo "Usage: [PLATFORM=<os/arch>] $0 <tag> <phases...>, e.g. $0 3-eclipse-temurin-25-alpine clean verify"
  echo "See https://hub.docker.com/_/maven for available tags"
  exit 1
fi
tag="$1"
shift
# allocate a tty only when there is one (e.g., not in CI)
tty=""
[ -t 0 ] && [ -t 1 ] && tty="-it"
set -- "maven:$tag" mvn "$@"
# Matrix builds share a checkout. Keep each container's build output private.
if [ "${FFMC_ISOLATE_TARGET:-}" = 1 ]; then
  set -- -v "$(pwd)/pom.xml:/workspace/pom.xml:ro" -v "$(pwd)/src:/workspace/src:ro" "$@"
else
  set -- -v "$(pwd):/workspace" "$@"
fi
if [ -n "$PLATFORM" ]; then
  set -- --platform "$PLATFORM" "$@"
fi
exec docker run $tty --rm \
  -v "$HOME/.m2/repository:/root/.m2/repository" \
  -w /workspace "$@"
