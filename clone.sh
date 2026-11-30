#!/bin/bash
TARGET="/home/runner/work/Gitlab/native-libs"
if [[ ! -d "$TARGET" ]]; then
  mkdir -p "$TARGET"
fi
DOCKERFILE="$TARGET/tree-sitter-dockerfile"
CSHARP="$TARGET/tree-sitter-c-sharp"
TS="$TARGET/tree-sitter"
JAVA="$TARGET/tree-sitter-java"
if [[ ! -d "$DOCKERFILE" ]]; then
  echo "tree-sitter grammar for DOCKERFILE doesn't exist , downloading it now  "
  git clone https://github.com/camdencheek/tree-sitter-dockerfile.git "$DOCKERFILE"
fi
if [[ ! -d "$JSON" ]]; then
  echo "tree-sitter grammar for JSON doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-json.git "$JSON"
fi
if [[ ! -d "$CSHARP" ]]; then
  echo "tree-sitter grammar for C# doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-c-sharp.git "$CSHARP"
fi
if [[ ! -d "$TS" ]]; then
  echo "tree-sitter  doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter.git "$TS"
fi
if [[ ! -d "$JAVA" ]]; then
  echo "tree-sitter grammar for Java doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-java.git "$JAVA"
fi



