package com.ahtat204.gitlab.presentation.components

import android.util.Log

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

    fun parse(source: String, language: Language): String {
        try {
            val value = when (language) {

                Language.JSON -> {
                    Log.e("JNI_CHECK", "1 About to call parseJsonToSExp ")
                    parseJsonToSExp(source)
                }
                //   Language.PYTHON -> parsePythonToSExp(source)
                // Language.CPP    -> parseCppToSExp(source)
                //Language.JAVA   -> parseJavaToSExp(source)


            }
            Log.e("JNI_CHECK", "1 After calling  parseJsonToSExp ")
            return value
        } catch (t: Throwable) {
            Log.e("JNI_CHECK", "Crashed while calling  parseJsonToSExp ")

            throw t
        }
    }

    fun forExtension(ext: String): Language? = Language.entries.find { it.extension == ext }

    // The JNI externals²ww
    private external fun parseJsonToSExp(sourceCode: String): String
//    private external fun parsePythonToSExp(source: String): String
    //  private external fun parseCppToSExp(source: String): String
    //private external fun parseJavaToSExp(source: String): String
}