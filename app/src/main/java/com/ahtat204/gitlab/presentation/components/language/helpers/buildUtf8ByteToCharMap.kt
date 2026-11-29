package com.ahtat204.gitlab.presentation.components.language.helpers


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