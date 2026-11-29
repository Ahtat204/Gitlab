package com.ahtat204.gitlab.presentation.components.language.helpers

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.ahtat204.gitlab.presentation.activities.ui.theme.Orange

fun styleForToken(tokenId: Int): SpanStyle? {
    Log.d("com.ahtat204.gitlab.logger", tokenId.toString())

    return when (tokenId) {

        1 -> SpanStyle(color = Color(0xFFF986FF)) // @property, @variable.member
        2 -> SpanStyle(color = Color(0xFF00FF16)) // @string
        3 -> SpanStyle(color = Color(0xFFD19A66)) // @number
        4 -> SpanStyle(color = Color(0xFF0076FF), fontWeight = FontWeight.Bold) // @boolean
        5 -> SpanStyle(
            color = Color(0xFFC678DD),
            fontWeight = FontWeight.Bold
        ) // @null / @constant.builtin
        6 -> SpanStyle(color = Color(0xFFFF0064)) // @escape
        7 -> SpanStyle(
            color = Color(0xFFFFDC00),
            fontWeight = FontWeight.Bold
        ) // @keyword (public, class, return, using)
        8 -> SpanStyle(color = Color(0xFFE5C07B)) // @type, @type.builtin, @constructor (int, string, MyClass)
        9 -> SpanStyle(color = Color(0xFFFF7900)) // @function, @method
        10 -> SpanStyle(color = Color(0xFF96DA77), fontStyle = FontStyle.Italic) // @comment
        11 -> SpanStyle(color = Color(0xFFFFFFFF)) // @variable, @variable.parameter
        12 -> SpanStyle(color = Color(0xFF00FF41))
        13 -> SpanStyle(color = Color(0xFF9A00FF))// @operator, @punctuation
        14 -> SpanStyle(color = Color(0xFFA800FF))
        15 -> SpanStyle(color = Color(0xFFFFD900))
        16 -> SpanStyle(color = Orange)

        else -> SpanStyle(color = Orange)
    }
}
