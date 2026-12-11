//
// Created by ahtat204 on 11/30/26.
//

#include "languageEntry.h"

#include <android/log.h>

#include "languageRegistry.h"

TSQuery* LanguageEntry::get_or_compile()
{
    std::call_once(init_flag, [this]() {
            const TSLanguage *lang = factory();
            if (!lang || scm_source.empty())
            {
                std::printf("the language highlight.scm is empty or the Tree-Sitter main Language function not found ");
                return;
            }
            const char* data = scm_source.data();
        
            uint32_t err_offset ;
            TSQueryError err_type ;
            TSQuery *raw = ts_query_new(
                lang,
                data,
                static_cast<uint32_t>(scm_source.size()),
                &err_offset,
                &err_type
            );

        if (raw==nullptr)
        {
            uint32_t start = err_offset > 20 ? err_offset - 20 : 0;
            uint32_t end = err_offset + 20 <scm_source.length()  ? err_offset + 20 : scm_source.length();
            __android_log_print(ANDROID_LOG_ERROR, "com.ahtat204.gitlab.tree-sitter",
                "Query error type=%d at offset %u: %.*s",
                err_type, err_offset, end - start, scm_source.data() + start);
        }
            compiled_query.reset(raw);
        });
    return compiled_query.get();
}
