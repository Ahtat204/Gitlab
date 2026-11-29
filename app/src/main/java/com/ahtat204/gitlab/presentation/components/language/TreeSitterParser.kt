package com.ahtat204.gitlab.presentation.components.language

enum class Language(val extension: String) {
    JSON(".json"),
    CSHARP(".cs"),
    DOCKERFILE("Dockerfile")
    //CPP(".cpp"),
    // JAVA(".java"),
    // add more as needed
}

object TreeSitterParser {
    fun forExtension(ext: String): Language? = Language.entries.find { it.extension == ext }
    external fun parseJsonToSExp(sourceCode: String): IntArray
    external fun parseCsharpToSExp(sourceCode: String): IntArray
    external fun parseDockerfileToSExp(sourceCode: String): IntArray

}