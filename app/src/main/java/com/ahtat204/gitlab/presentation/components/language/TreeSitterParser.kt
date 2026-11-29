package com.ahtat204.gitlab.presentation.components.language

object TreeSitterParser {
    fun forExtension(ext: String): Language? = Language.entries.find { it.extension == ext }
    external fun parseJsonToSExp(sourceCode: String): IntArray
    external fun parseCsharpToSExp(sourceCode: String): IntArray

}