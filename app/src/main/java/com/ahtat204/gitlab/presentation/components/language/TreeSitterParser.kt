package com.ahtat204.gitlab.presentation.components.language

/**
 * Supported programming and configuration languages for native Tree-sitter syntax highlighting.
 *
 * @property extension The file extension or exact filename identifier (e.g., `".json"`,
 *                     `".cs"`, `"Dockerfile"`) associated with the language.
 */
enum class Language(val extension: String) {
    /** JavaScript Object Notation (`.json`). */
    JSON(".json"),

    /** C# source code (`.cs`). */
    CSHARP(".cs"),

    /** Container build definition (`Dockerfile`). */
    DOCKERFILE("Dockerfile")
    //CPP(".cpp"),
    // JAVA(".java"),
    // add more as needed
}

/**
 * JNI bridge to the native Tree-sitter C++ parsers for extracting syntax-highlighting token spans.
 *
 * Each `parse*` method returns a flat [IntArray] composed of consecutive triplets
 * `[startByte, endByte, tokenId]`, where:
 * - `startByte` is the inclusive UTF-8 byte offset of the token in `sourceCode`.
 * - `endByte` is the exclusive UTF-8 byte offset of the token in `sourceCode`.
 * - `tokenId` is a unified semantic token identifier mapped to a `SpanStyle` on the UI layer.
 *
 * @note Byte offsets are UTF-8 encoded and must be converted to UTF-16 character indices
 *       before applying spans to a Kotlin [String] or Compose `AnnotatedString` when multi-byte
 *       characters are present.
 */
object TreeSitterParser {

    /**
     * Resolves a supported [Language] from a file extension or filename.
     *
     * @param ext The file extension (including the leading dot, e.g., `".cs"`) or exact
     *            filename (e.g., `"Dockerfile"`).
     * @return The matching [Language], or `null` if the file type is unsupported.
     */
    fun forExtension(ext: String): Language? = Language.entries.find { it.extension == ext }

    /**
     * Parses JSON content into flattened syntax-highlighting token spans.
     *
     * @param sourceCode Raw JSON text to highlight.
     * @return Flat [IntArray] of `[startByte, endByte, tokenId]` triplets, or an empty array if
     *         no tokens matched.
     */
    external fun parseJsonToSExp(sourceCode: String): IntArray

    /**
     * Parses C# source code into flattened syntax-highlighting token spans.
     *
     * @param sourceCode Raw C# source text to highlight.
     * @return Flat [IntArray] of `[startByte, endByte, tokenId]` triplets, or an empty array if
     *         no tokens matched.
     */
    external fun parseCsharpToSExp(sourceCode: String): IntArray

    /**
     * Parses Dockerfile instructions into flattened syntax-highlighting token spans.
     *
     * @param sourceCode Raw Dockerfile text to highlight.
     * @return Flat [IntArray] of `[startByte, endByte, tokenId]` triplets, or an empty array if
     *         no tokens matched.
     */
    external fun parseDockerfileToSExp(sourceCode: String): IntArray
}
