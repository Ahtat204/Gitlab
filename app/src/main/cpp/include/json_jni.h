//
// Created by ahtat204 on 11/29/26.
//

#ifndef GITLAB_JSON_JNI_H
#define GITLAB_JSON_JNI_H
#include "tree_sitter/parser.h"

constexpr  auto  JSON_HIGHLIGHT_QUERY=R"(
  (string) @string

  (pair
    key: (_) @string.special.key)

  (number) @number

  [
    (null)
    (true)
    (false)
  ] @constant.builtin

  (escape_sequence) @escape

  (comment) @comment
)";
extern "C" const TSLanguage *tree_sitter_json(void);
extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_parseJsonToSExp(
        JNIEnv *env,
        jobject /* this */,
       jstring sourceCode) ;
#endif //GITLAB_JSON_JNI_H