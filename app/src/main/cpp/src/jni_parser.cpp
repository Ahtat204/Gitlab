//
// Created by ahtat204 on 11/30/26.
//
#include "jni_parser.h"

#include <algorithm>
#include <android/log.h>
#include "tree_sitter/parser.h"
#include "tree_sitter/api.h"
#include "embedded_queries.hpp"
#include <jni.h>
#include <vector>

#include "languageEntry.h"
#include "languageRegistry.h"
#include "utils.h"
using namespace ts_queries;
extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_nativeParser(
    JNIEnv* env,
    jobject /* this */,
    const jbyteArray code,
    const jint languageId)
{
    LanguageRegistry& registry=LanguageRegistry::instance();
    LanguageEntry *entry = registry.get(languageId);
    jboolean isCopy = JNI_FALSE;
    LOGD("Entering Cpp Code");
    if (code == nullptr)
    {
        LOGE("source code is null");
        return env->NewIntArray(0);
    }

    if (languageId < 0 || languageId > registry.count)
    {
        LOGE("LanguageID is bigger than the array of function pointers");
        return nullptr;
    }
    LOGD("languageId %d", languageId);
    LOGD("converting the ByteArray source code to a C string");
    const jsize length = env->GetArrayLength(code);
    const auto data = env->GetByteArrayElements(code, &isCopy);
    if (data == nullptr)
    {
        LOGE("source code is null");
        return nullptr;
    }
    LOGD("data is not null,proceeding");

    const auto lang = registry.entries.at(languageId).factory();
    if (lang == nullptr)
    {
        LOGD("language pointer is null");
        throw errno;
    }
    LOGD("size of the query is %d", JSON_HIGHLIGHT_QUERY.size());
    LOGD(JSON_HIGHLIGHT_QUERY.data());
    const auto parser = ts_parser_new();
    ts_parser_set_language(parser, lang);
    auto tree = ts_parser_parse_string(parser, nullptr,
                                       reinterpret_cast<const char*>(data),
                                       static_cast<uint32_t>(length));
    env->ReleaseByteArrayElements(code, data, 0);
    const TSNode root = ts_tree_root_node(tree);
    uint32_t errorOffset = 0;
    TSQueryError errorType = TSQueryErrorNone;
    TSQuery *query = entry->get_or_compile();
    /*TSQuery* query = ts_query_new(
        lang,
        JSON_HIGHLIGHT_QUERY.data(),
        (static_cast<uint32_t>(JSON_HIGHLIGHT_QUERY.size())),
        &errorOffset,
        &errorType
    );*/
    std::vector<jint> spans;
    LOGD("check if query is not null");
    if (query == nullptr)
    {
        LOGE("ts_query failed ,error_type=%d,error_offset=%u,near '%.5s'",static_cast<int>(errorType),errorOffset,JSON_HIGHLIGHT_QUERY.data()+(errorOffset<JSON_HIGHLIGHT_QUERY.size() ?errorOffset:0));
        return {};
    }
    LOGI(" query is not null");
    TSQueryCursor* cursor = ts_query_cursor_new();
    LOGI(" cursor is not null");
    ts_query_cursor_exec(cursor, query, root);
    LOGI(" root is not null");
    TSQueryMatch match;
    uint32_t captureIndex = 0;
    while (ts_query_cursor_next_capture(cursor, &match, &captureIndex))
    {
        TSQueryCapture capture = match.captures[captureIndex];
        uint32_t nameLen = 0;
        const char* captureName = ts_query_capture_name_for_id(query, capture.index, &nameLen);

        int tokenId = mapCaptureToTokenId(captureName, nameLen);
        if (tokenId != 0)
        {
            spans.push_back(static_cast<jint>(ts_node_start_byte(capture.node)));
            spans.push_back(static_cast<jint>(ts_node_end_byte(capture.node)));
            spans.push_back(tokenId);
        }
    }
    ts_query_cursor_delete(cursor);
    //ts_query_delete(query);
    ts_tree_delete(tree);
    ts_parser_delete(parser);
    const auto result = env->NewIntArray(static_cast<jsize>(spans.size()));
    if (!spans.empty())
    {
        env->SetIntArrayRegion(result, 0, static_cast<jsize>(spans.size()), spans.data());
    }
    return result;
}
