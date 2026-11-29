//
// Created by ahtat204 on 11/29/26.
//

#ifndef GITLAB_DOCKERFILE_JNI_H
#define GITLAB_DOCKERFILE_JNI_H
#include <jni.h>

#include "tree_sitter/parser.h"

constexpr  auto  DOCKERFILE_HIGHLIGHT_QUERY=R"(
[
	"FROM"
	"AS"
	"RUN"
	"CMD"
	"LABEL"
	"EXPOSE"
	"ENV"
	"ADD"
	"COPY"
	"ENTRYPOINT"
	"VOLUME"
	"USER"
	"WORKDIR"
	"ARG"
	"ONBUILD"
	"STOPSIGNAL"
	"HEALTHCHECK"
	"SHELL"
	"MAINTAINER"
	"CROSS_BUILD"
	(heredoc_marker)
	(heredoc_end)
] @keyword

[
	":"
	"@"
] @operator

(comment) @comment


(image_spec
	(image_tag
		":" @punctuation.special)
	(image_digest
		"@" @punctuation.special))

[
	(double_quoted_string)
	(single_quoted_string)
	(json_string)
	(heredoc_line)
] @string

(expansion
  [
	"$"
	"{"
	"}"
  ] @punctuation.special
) @none

((variable) @constant
 (#match? @constant "^[A-Z][A-Z_0-9]*$"))


)";
extern "C" inline const TSLanguage* tree_sitter_dockerfile(void)
{
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_parseDockerfileToSExp(
        JNIEnv *env,
        jobject /* this */,
       jstring sourceCode) ;


#endif //GITLAB_DOCKERFILE_JNI_H