#!/usr/bin/env bash
# Use the versioned hooks in .githooks for this clone.
set -e
cd "$(git rev-parse --show-toplevel)"
git config core.hooksPath .githooks
chmod +x .githooks/*
echo "Git hooks enabled (core.hooksPath=.githooks)."
