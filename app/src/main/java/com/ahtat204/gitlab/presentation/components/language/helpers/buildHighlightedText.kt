package com.ahtat204.gitlab.presentation.components.language.helpers

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import com.ahtat204.gitlab.presentation.components.language.Language
import com.ahtat204.gitlab.presentation.components.language.TreeSitterParser.parseCsharpToSExp
import com.ahtat204.gitlab.presentation.components.language.TreeSitterParser.parseDockerfileToSExp
import com.ahtat204.gitlab.presentation.components.language.TreeSitterParser.parseJsonToSExp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun buildHighlightedText(sourceCode: String, language: Language): AnnotatedString =
    withContext(Dispatchers.Default) {
        //val rawSpans = parseJsonToSExp(sourceCode)
        val rawSpans = when (language) {
            Language.JSON -> parseJsonToSExp(sourceCode)
            Language.CSHARP -> parseCsharpToSExp(sourceCode)
            Language.DOCKERFILE -> parseDockerfileToSExp(sourceCode)
        }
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