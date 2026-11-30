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
    private:
    LanguageRegistry() = default;
    std::array<LanguageEntry, 3> entries{
        LanguageEntry{tree_sitter_dockerfile,    ts_queries::DOCKERFILE_HIGHLIGHT_QUERY},
        LanguageEntry{tree_sitter_c_sharp, ts_queries::CSHARP_HIGHLIGHT_QUERY},
        LanguageEntry{tree_sitter_json,   ts_queries::JSON_HIGHLIGHT_QUERY}
    };

};


#endif //GITLAB_LANGUAGEREGISTRY_H