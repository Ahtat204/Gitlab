//
// Created by ahtat204 on 11/30/26.
//

#ifndef GITLAB_LANGUAGEREGISTRY_H
#define GITLAB_LANGUAGEREGISTRY_H
#include <array>
#include <embedded_queries.hpp>
#include "jni_parser.h"
#include "languageEntry.h"



struct  LanguageRegistry
{
    static LanguageRegistry &instance();
    LanguageEntry *get(int lang_id);
    void clear();
    LanguageRegistry() = default;
    std::array<LanguageEntry, 4> entries{
        LanguageEntry{tree_sitter_json,   ts_queries::JSON_HIGHLIGHT_QUERY},
        LanguageEntry{tree_sitter_c_sharp, ts_queries::CSHARP_HIGHLIGHT_QUERY},
        LanguageEntry{tree_sitter_dockerfile,    ts_queries::DOCKERFILE_HIGHLIGHT_QUERY},
        LanguageEntry{tree_sitter_java,ts_queries::JAVA_HIGHLIGHT_QUERY}
    };
    size_t count=entries.size();

};


#endif //GITLAB_LANGUAGEREGISTRY_H