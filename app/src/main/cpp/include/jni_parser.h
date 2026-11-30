//
// Created by ahtat204 on 11/30/26.
//

#ifndef GITLAB_PARSER_H
#define GITLAB_PARSER_H
#include <jni.h>
#include <tree_sitter/api.h>
#include "tree_sitter/parser.h"

struct TSQueryDeleter
{
    void operator()(TSQuery* q) const noexcept
    {
        if (q != nullptr)
        {
            ts_query_delete(q);
        }
    }
};


extern "C" {
const TSLanguage* tree_sitter_go(void);
const TSLanguage* tree_sitter_python(void);
const TSLanguage* tree_sitter_yaml(void);
const TSLanguage* tree_sitter_typescript(void);
const TSLanguage* tree_sitter_json(void);
const TSLanguage* tree_sitter_dockerfile(void);
const TSLanguage* tree_sitter_c_sharp(void);
const TSLanguage* tree_sitter_java(void);
}

/*using LanguageFactory= const TSLanguage *(*)();
static constexpr LanguageFactory factory[]={
    tree_sitter_json,
    tree_sitter_c_sharp,
    tree_sitter_dockerfile,
    tree_sitter_java,
};
static constexpr size_t kLanguagesCount = sizeof(factory) / sizeof(factory[0]);*/
extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_nativeParser(
    JNIEnv* env,
    jobject /* this */,
    jbyteArray sourceCode,
    jint languageId);
#endif //GITLAB_PARSER_H
