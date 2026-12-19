#!/bin/sh
# Runs Maven in an official Maven image; the image's C library (glibc, or musl for -alpine) is the one the bindings
# link to. Set PLATFORM (e.g. linux/amd64, linux/arm64) to choose the architecture; emulated if not the host's.
if [ $# -lt 2 ]; then
  echo "Usage: [PLATFORM=<os/arch>] $0 <tag> <phases...>, e.g. $0 3-eclipse-temurin-25-alpine clean verify"
  echo "See https://hub.docker.com/_/maven for available tags"
  exit 1
fi
groupId=$(mvn help:evaluate -Dexpression=project.groupId -q -DforceStdout)
artifactId=$(mvn help:evaluate -Dexpression=project.artifactId -q -DforceStdout)
version=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)
tag="$1"
shift
# allocate a tty only when there is one (e.g., not in CI)
tty=""
[ -t 0 ] && [ -t 1 ] && tty="-it"
platform=""
[ -n "$PLATFORM" ] && platform="--platform $PLATFORM"
docker run $tty --rm $platform \
  --name "$artifactId" \
  -v "$HOME/.m2":/root/.m2 \
  -v "$(pwd)":/usr/src/$groupId/$artifactId/$version \
  -w /usr/src/$groupId/$artifactId/$version \
  maven:"$tag" mvn "$@"
