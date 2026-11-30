package com.ahtat204.gitlab.presentation.components.language

/**
 * Supported programming and configuration languages for native Tree-sitter syntax highlighting.
 * is it very critical to make the Id equal to the index of the function pointer in app/src/main/cpp/include/jni_parser.h (factory[])
 * @property extension The file extension or exact filename identifier (e.g., `".json"`,
 *                     `".cs"`, `"Dockerfile"`) associated with the language.
 */
enum class Language(val extension: String, val id: Int) {
    /** JavaScript Object Notation (`.json`). */
    JSON(".json", 0),

    /** C# source code (`.cs`). */
    CSHARP(".cs", 1),

    /** Container build definition (`Dockerfile`). */
    DOCKERFILE("Dockerfile", 2),
    JAVA(".java", 3),
    PYTHON(".py", 4),
    YAML(".yaml", 5),
    YML(".yml", 5),
    GO(".go", 6),
    TYPESCRIPT(".ts", 7)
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
    external fun nativeParser(source: ByteArray, languageId: Int): IntArray
}
