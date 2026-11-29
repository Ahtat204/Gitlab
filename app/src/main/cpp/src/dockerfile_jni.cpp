//
// Created by ahtat204 on 11/29/26.
//

#include "../include/dockerfile_jni.h"
#include <jni.h>
#include <format>
#include <vector>
#include <android/log.h>
#include "../include/utils.h"
#include "tree_sitter/parser.h"
#include "tree_sitter/api.h"
#include <android/log.h>
#include <tree_sitter/api.h>

#include "utils.h"

extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_parseDockerfileToSExp(
        JNIEnv *env,
        jobject /* this */,
         jstring sourceCode) {
    LOGD("Entering Cpp Code");
    if (sourceCode == nullptr) {
        LOGE("source code is null");
        return env->NewIntArray(0);
    }

    const char *code = env->GetStringUTFChars(sourceCode, nullptr);
    const auto codeLen = static_cast<uint32_t>(strlen(code));

    const TSLanguage *lang = tree_sitter_dockerfile();
    TSParser *parser = ts_parser_new();
    ts_parser_set_language(parser, lang);

    TSTree *tree = ts_parser_parse_string(parser, nullptr, code, codeLen);
   const TSNode root = ts_tree_root_node(tree);
    char *sexp = ts_node_string(root);
    LOGD("Dockerfile AST: %s", sexp);
    free(sexp);
    uint32_t errorOffset = 0;
    TSQueryError errorType = TSQueryErrorNone;
    TSQuery *query = ts_query_new(
            lang,
            DOCKERFILE_HIGHLIGHT_QUERY,
            static_cast<uint32_t>(strlen(DOCKERFILE_HIGHLIGHT_QUERY)),
            &errorOffset,
            &errorType
    );

    std::vector<jint> spans;
    LOGD("check if query is not null");
    if (query != nullptr) {
        LOGI(" query is not null");
        TSQueryCursor *cursor = ts_query_cursor_new();
        ts_query_cursor_exec(cursor, query, root);

        TSQueryMatch match;
        uint32_t captureIndex = 0;
        while (ts_query_cursor_next_capture(cursor, &match, &captureIndex)) {
            TSQueryCapture capture = match.captures[captureIndex];
            uint32_t nameLen = 0;
            const char *captureName = ts_query_capture_name_for_id(query, capture.index, &nameLen);

            int tokenId = mapCaptureToTokenId(captureName, nameLen);
            if (tokenId != 0) {
                spans.push_back(static_cast<jint>(ts_node_start_byte(capture.node)));
                spans.push_back(static_cast<jint>(ts_node_end_byte(capture.node)));
                spans.push_back(tokenId);
            }
        }
        ts_query_cursor_delete(cursor);
        ts_query_delete(query);
    }

    ts_tree_delete(tree);
    ts_parser_delete(parser);
    env->ReleaseStringUTFChars(sourceCode, code);

    const auto result = env->NewIntArray(static_cast<jsize>(spans.size()));
    if (!spans.empty()) {
        env->SetIntArrayRegion(result, 0, static_cast<jsize>(spans.size()), spans.data());
    }
    return result;
}
