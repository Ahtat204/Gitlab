package com.ahtat204.gitlab.presentation.components

import androidx.compose.runtime.Composable
import com.ahtat204.gitlab.presentation.components.language.Language
import com.ahtat204.gitlab.presentation.components.language.TreeSitterParser
import com.ahtat204.gitlab.presentation.components.language.csharp.CsharpCodeViewer
import com.ahtat204.gitlab.presentation.components.language.json.JsonCodeViewer
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.File

@Composable
fun FileContent(file: File) {

    file?.let {
        val name = file.name
        val rawTextBlob = file.rawTextBlob
        if (name != null && rawTextBlob != null) {
            val regex = Regex("""\.[^.]+$""")
            val matchResult = regex.find(name)?.value ?: return
            val language = TreeSitterParser.forExtension(matchResult) ?: return
            when (language) {
                Language.JSON -> {
                    JsonCodeViewer(rawTextBlob)
                }

                Language.CSHARP -> {
                    CsharpCodeViewer(rawTextBlob)
                }
            }

        }
    }

}