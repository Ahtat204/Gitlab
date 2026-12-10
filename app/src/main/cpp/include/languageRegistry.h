//
// Created by ahtat204 on 11/30/26.
//

#ifndef GITLAB_LANGUAGEREGISTRY_H
#define GITLAB_LANGUAGEREGISTRY_H

#include <array>
#include <embedded_queries.hpp>
#include "jni_parser.h"
#include "languageEntry.h"


struct LanguageRegistry {
    static LanguageRegistry &instance();

    LanguageEntry *get(uint16_t lang_id);

    void clear();

    LanguageRegistry() = default;

    std::array<LanguageEntry, 12> entries = {
            LanguageEntry{tree_sitter_json, ts_queries::JSON},
            LanguageEntry{tree_sitter_c_sharp, ts_queries::CSHARP},
            LanguageEntry{tree_sitter_dockerfile, ts_queries::DOCKERFILE},
            LanguageEntry{tree_sitter_java, ts_queries::JAVA},
            LanguageEntry{tree_sitter_python, ts_queries::PYTHON},
            LanguageEntry{tree_sitter_yaml, ts_queries::YAML},
            LanguageEntry{tree_sitter_go, ts_queries::GO},
            LanguageEntry{tree_sitter_typescript, ts_queries::TYPESCRIPT},
            LanguageEntry{tree_sitter_proto, ts_queries::PROTO},
            LanguageEntry{tree_sitter_sql, ts_queries::SQL},
            LanguageEntry{tree_sitter_bash, ts_queries::BASH},
            LanguageEntry{tree_sitter_javascript, ts_queries::JAVASCRIPT}
    };
    size_t count = entries.size();
};


#endif //GITLAB_LANGUAGEREGISTRY_H
