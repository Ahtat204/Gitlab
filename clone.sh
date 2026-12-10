#!/usr/bin/env bash
set -euo pipefail

: "${ROOT_DR:?ROOT_DR environment variable must be set}"

if [[ -d "${ROOT_DR}/native-libs" ]]; then
  mv "${ROOT_DR}/native-libs" "${ROOT_DR}/.libs"
fi

TARGET="${ROOT_DR}/.libs"
mkdir -p "$TARGET"

# Format: "dir_name|repo_url|pinned_tag_or_commit"
GRAMMARS=(
  "tree-sitter|https://github.com/tree-sitter/tree-sitter.git|v0.25.3"
  "tree-sitter-dockerfile|https://github.com/camdencheek/tree-sitter-dockerfile.git|v0.2.0"
  "tree-sitter-json|https://github.com/tree-sitter/tree-sitter-json.git|v0.24.8"
  "tree-sitter-c-sharp|https://github.com/tree-sitter/tree-sitter-c-sharp.git|v0.23.1"
  "tree-sitter-java|https://github.com/tree-sitter/tree-sitter-java.git|v0.23.5"
  "tree-sitter-typescript|https://github.com/tree-sitter/tree-sitter-typescript.git|v0.23.2"
  "tree-sitter-javascript|https://github.com/tree-sitter/tree-sitter-javascript.git|v0.23.1"
  "tree-sitter-python|https://github.com/tree-sitter/tree-sitter-python.git|v0.23.6"
  "tree-sitter-go|https://github.com/tree-sitter/tree-sitter-go.git|v0.23.4"
  "tree-sitter-yaml|https://github.com/tree-sitter-grammars/tree-sitter-yaml.git|v0.7.0"
  "tree-sitter-proto|https://github.com/coder3101/tree-sitter-proto.git|0.6.1"
  "tree-sitter-sql|https://github.com/DerekStride/tree-sitter-sql.git|gh-pages"
  "tree-sitter-bash|https://github.com/tree-sitter/tree-sitter-bash.git|master"
)

clone_repo() {
  local name="$1"
  local url="$2"
  local ref="$3"
  local dest="$TARGET/$name"

  if [[ -d "$dest" ]]; then
    return 0
  fi

  echo "Cloning $name ($ref)..."
  # --depth 1 + --single-branch skips years of git history (downloads in ~1 second!)
  git clone --quiet --depth 1 --branch "$ref" --single-branch "$url" "$dest"
}

for entry in "${GRAMMARS[@]}"; do
  IFS="|" read -r name url ref <<< "$entry"
  clone_repo "$name" "$url" "$ref" &
done

# Wait for all parallel clones to finish and fail if any clone failed
wait
echo "All Tree-sitter dependencies ready in $TARGET"
