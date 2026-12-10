//
// Created by ahtat204 on 11/30/26.
//

#include "languageEntry.h"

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
        
            uint32_t err_offset = 0;
            TSQueryError err_type = TSQueryErrorNone;
            TSQuery *raw = ts_query_new(
                lang,
                data,
                static_cast<uint32_t>(scm_source.size()),
                &err_offset,
                &err_type
            );
            compiled_query.reset(raw);
        });
    return compiled_query.get();
}
