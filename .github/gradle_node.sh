#!/usr/bin/env bash
# Runs one task of a node: a Stonecutter node as :<node>:<task>, a separate build under legacy/ in its own directory.
# Usage: gradle_node.sh <node> <task> [gradle args ...]
node=$1 task=$2
shift 2
if [ -d "legacy/$node" ]; then
    exec ./gradlew -p "legacy/$node" "$@" "$task"
fi
exec ./gradlew "$@" ":$node:$task"
