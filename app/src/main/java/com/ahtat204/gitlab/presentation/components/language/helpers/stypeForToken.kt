package com.ahtat204.gitlab.presentation.components.language.helpers

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

fun styleForToken(tokenId: Int): SpanStyle? = when (tokenId) {
    1 -> SpanStyle(color = Color(0xFFF986FF)) // @property, @variable.member
    2 -> SpanStyle(color = Color(0xFF00FF16)) // @string
    3 -> SpanStyle(color = Color(0xFFD19A66)) // @number
    4 -> SpanStyle(color = Color(0xFF0076FF), fontWeight = FontWeight.Bold) // @boolean
    5 -> SpanStyle(
        color = Color(0xFFC678DD),
        fontWeight = FontWeight.Bold
    ) // @null / @constant.builtin
    6 -> SpanStyle(color = Color(0xFF56B6C2)) // @escape
    7 -> SpanStyle(
        color = Color(0xFFC678DD),
        fontWeight = FontWeight.Bold
    ) // @keyword (public, class, return, using)
    8 -> SpanStyle(color = Color(0xFFE5C07B)) // @type, @type.builtin, @constructor (int, string, MyClass)
    9 -> SpanStyle(color = Color(0xFF61AFEF)) // @function, @method
    10 -> SpanStyle(color = Color(0xFF5C6370), fontStyle = FontStyle.Italic) // @comment
    11 -> SpanStyle(color = Color(0xFFE06C75)) // @variable, @variable.parameter
    12 -> SpanStyle(color = Color(0xFFABB2BF)) // @operator, @punctuation
    else -> null
}
