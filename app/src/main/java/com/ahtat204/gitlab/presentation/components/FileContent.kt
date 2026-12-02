package com.ahtat204.gitlab.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.File
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownParagraph
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

@Composable
fun FileContent(file: File) {

    file?.let {
        val name = file.name
        val rawTextBlob = file.rawTextBlob
        if (name.equals("readme")) {

        }
        if (name != null && rawTextBlob != null) {
            val regex = Regex("""\.[^.]+$""")
            val matchResult = regex.find(name)?.value ?: name
            if (matchResult == ".md") {
                Markdown(
                    content = rawTextBlob,
                    colors = markdownColor(
                        text = Color.White,
                        codeBackground = Color.Green,
                        inlineCodeBackground = Color.Red,
                        dividerColor = Color.Magenta,
                        tableBackground = Color.Yellow,
                    ),
                    typography = markdownTypography(h1 = MaterialTheme.typography.headlineLarge),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    components = markdownComponents(
                        paragraph = { model ->
                            MarkdownParagraph(model.content, model.node)
                        }
                    )
                )
            }
        }
    }

}