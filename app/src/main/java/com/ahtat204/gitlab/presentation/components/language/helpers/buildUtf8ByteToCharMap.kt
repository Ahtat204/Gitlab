package com.ahtat204.gitlab.presentation.components.language.helpers


/**
 * Builds a lookup table mapping UTF-8 byte offsets to UTF-16 character indices in [text].
 *
 * Native Tree-sitter parsers operate on UTF-8 encoded buffers and return token boundaries as
 * UTF-8 byte offsets, whereas Kotlin [String] and Jetpack Compose `AnnotatedString` index text
 * by UTF-16 `Char` code units. This function precomputes an $O(1)$ lookup array so native
 * byte spans can be safely translated without shifting highlights or throwing
 * [IndexOutOfBoundsException] on multi-byte Unicode characters (e.g., emojis, accented letters,
 * or CJK characters).
 *
 * ### Mapping Rules
 * - Each byte belonging to a multi-byte UTF-8 sequence maps to the starting UTF-16 `charIdx`
 *   of that Unicode code point.
 * - Surrogate pairs (4-byte UTF-8 characters / supplementary plane code points) advance
 *   `charIdx` by `2` (`Character.charCount(codePoint)`).
 * - The sentinel entry at `map[utf8Len]` maps to `text.length` to support exclusive `endByte`
 *   boundaries at the end of the string.
 *
 * @param text The source code string whose UTF-8 byte offsets need to be translated.
 * @return An [IntArray] of size `utf8ByteLength + 1`, where `result[byteOffset]` yields the
 *         corresponding UTF-16 character index in [text].
 */
fun buildUtf8ByteToCharMap(text: String): IntArray {
    val utf8Len = text.encodeToByteArray().size
    val map = IntArray(utf8Len + 1)
    var byteIdx = 0
    var charIdx = 0
    while (charIdx < text.length) {
        val codePoint = text.codePointAt(charIdx)
        val charCount = Character.charCount(codePoint)
        val utf8Bytes = when {
            codePoint <= 0x7F -> 1
            codePoint <= 0x7FF -> 2
            codePoint <= 0xFFFF -> 3
            else -> 4
        }
        for (b in 0 until utf8Bytes) {
            if (byteIdx + b <= utf8Len) {
                map[byteIdx + b] = charIdx
            }
        }
        byteIdx += utf8Bytes
        charIdx += charCount
    }
    map[utf8Len] = text.length
    return map
}
