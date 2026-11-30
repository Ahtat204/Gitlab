#!/bin/bash
### refactor
if [[  -d "${ROOT_DR}/native-libs" ]]; then
  mv "${ROOT_DR}/native-libs"  "${ROOT_DR}/.libs"
fi
TARGET="${ROOT_DR}/.libs"
if [[ ! -d "$TARGET" ]]; then
  mkdir -p "$TARGET"
fi
DOCKERFILE="$TARGET/tree-sitter-dockerfile"
JSON="$TARGET/tree-sitter-json"
CSHARP="$TARGET/tree-sitter-c-sharp"
TS="$TARGET/tree-sitter"
JAVA="$TARGET/tree-sitter-java"
TSC="$TARGET/tree-sitter-typescript"
PYTHON="$TARGET/tree-sitter-python"
GO="$TARGET/tree-sitter-go"
YAML="$TARGET/tree-sitter-yaml"
if [[ ! -d "$DOCKERFILE" ]]; then
  echo "tree-sitter grammar for DOCKERFILE doesn't exist , downloading it now  "
  git clone https://github.com/camdencheek/tree-sitter-dockerfile.git "$DOCKERFILE"
fi
if [[ ! -d "$JSON" ]]; then  ## JSON
  echo "tree-sitter grammar for JSON doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-json.git "$JSON"
fi
if [[ ! -d "$CSHARP" ]]; then  ## C#
  echo "tree-sitter grammar for C# doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-c-sharp.git "$CSHARP"
fi
if [[ ! -d "$TS" ]]; then
  echo "tree-sitter  doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter.git "$TS"
fi
if [[ ! -d "$JAVA" ]]; then  ## Java
  echo "tree-sitter grammar for Java doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-java.git "$JAVA"
fi
if [[ ! -d "$TSC" ]]; then  ##   ## Typescript
  echo "tree-sitter grammar for Typescript doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-typescript.git "$TSC"
fi
if [[ ! -d "$PYTHON" ]]; then  ##   ## Typescript
  echo "tree-sitter grammar for python doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-python.git "$PYTHON"
fi
if [[ ! -d "$GO" ]]; then  ##   ## Typescript
  echo "tree-sitter grammar for go doesn't exist , downloading it now  "
git clone https://github.com/tree-sitter/tree-sitter-go.git "$GO"
fi
if [[ ! -d "$YAML" ]]; then
    echo "tree-sitter grammar for yaml doesn't exist , downloading it now  "
   git clone https://github.com/tree-sitter-grammars/tree-sitter-yaml.git "$YAML"
fi


