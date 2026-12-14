#!/bin/sh
DIR="$(cd "$(dirname "$0")" && pwd)"
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
echo "gradle no está en PATH" >&2
exit 1
