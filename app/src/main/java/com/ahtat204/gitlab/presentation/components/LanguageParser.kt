package com.ahtat204.gitlab.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class Language(val extension: String) {
    JSON(".json"),
    //PYTHON(".py"),
    //CPP(".cpp"),
    // JAVA(".java"),
    // add more as needed
}

object LanguageParser {
    init {
        System.loadLibrary("ts_bridge")
    }

    fun parse(source: String, language: Language): IntArray {
        return when (language) {
            Language.JSON -> {
                parseJsonToSExp(source)
            }
        }
    }

    fun forExtension(ext: String): Language? = Language.entries.find { it.extension == ext }
    private external fun parseJsonToSExp(sourceCode: String): IntArray
    private fun styleForToken(tokenId: Int): SpanStyle? = when (tokenId) {
        1 -> SpanStyle(color = Color(0xFFE06C75)) // @property (JSON key)
        2 -> SpanStyle(color = Color(0xFF98C379)) // @string
        3 -> SpanStyle(color = Color(0xFFD19A66)) // @number
        4 -> SpanStyle(color = Color(0xFF56B6C2), fontWeight = FontWeight.Bold) // @boolean
        5 -> SpanStyle(color = Color(0xFFC678DD), fontWeight = FontWeight.Bold) // @null
        6 -> SpanStyle(color = Color(0xFF56B6C2)) // @escape
        else -> null
    }

    suspend fun buildHighlightedText(sourceCode: String): AnnotatedString =
        withContext(Dispatchers.Default) {
            val rawSpans = parseJsonToSExp(sourceCode)
            val byteToChar = buildUtf8ByteToCharMap(sourceCode)

            buildAnnotatedString {
                append(sourceCode)
                var i = 0
                while (i + 2 < rawSpans.size) {
                    val startByte = rawSpans[i]
                    val endByte = rawSpans[i + 1]
                    val tokenId = rawSpans[i + 2]
                    i += 3

                    val startChar = byteToChar.getOrElse(startByte) { sourceCode.length }
                    val endChar = byteToChar.getOrElse(endByte) { sourceCode.length }
                    val style = styleForToken(tokenId)

                    if (style != null && startChar < endChar) {
                        addStyle(style, startChar, endChar)
                    }
                }
            }
        }

    private fun buildUtf8ByteToCharMap(text: String): IntArray {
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
}