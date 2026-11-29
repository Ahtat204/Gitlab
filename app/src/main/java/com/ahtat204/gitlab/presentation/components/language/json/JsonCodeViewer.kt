package com.ahtat204.gitlab.presentation.components.language.json

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahtat204.gitlab.presentation.components.language.Language
import com.ahtat204.gitlab.presentation.components.language.helpers.buildHighlightedText

@Composable
fun JsonCodeViewer(rawJson: String, modifier: Modifier = Modifier) {
    var highlighted by remember(rawJson) { mutableStateOf(AnnotatedString(rawJson)) }

    LaunchedEffect(rawJson) {
        highlighted = buildHighlightedText(sourceCode = rawJson, Language.JSON)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(12.dp)
    ) {
        BasicText(
            text = highlighted,
            style = TextStyle(
                color = Color(0xFFABB2BF),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        )
    }

}