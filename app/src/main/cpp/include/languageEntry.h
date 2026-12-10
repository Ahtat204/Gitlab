//
// Created by ahtat204 on 11/30/26.
//

#ifndef GITLAB_LANGUAGEENTRY_H
#define GITLAB_LANGUAGEENTRY_H

#include <mutex>
#include <string_view>

#include "jni_parser.h"
#include "utils.h"

extern "C" {
const TSLanguage *tree_sitter_go(void);
const TSLanguage *tree_sitter_python(void);
const TSLanguage *tree_sitter_yaml(void);
const TSLanguage *tree_sitter_typescript(void);
const TSLanguage *tree_sitter_json(void);
const TSLanguage *tree_sitter_dockerfile(void);
const TSLanguage *tree_sitter_c_sharp(void);
const TSLanguage *tree_sitter_java(void);
const TSLanguage *tree_sitter_proto(void);
const TSLanguage *tree_sitter_sql(void);
const TSLanguage *tree_sitter_bash(void);
const TSLanguage *tree_sitter_javascript(void);
}
using UniqueTSQuery = std::unique_ptr<TSQuery, TSQueryDeleter>;

struct LanguageEntry {
    const TSLanguage *(*factory)();

    std::string_view scm_source;
    std::once_flag init_flag;
    UniqueTSQuery compiled_query{UniqueTSQuery{}};

    TSQuery *get_or_compile();

    LanguageEntry(const TSLanguage *(*f)(), std::string_view scm) noexcept
            : factory(f), scm_source(scm) {}
};


#endif //GITLAB_LANGUAGEENTRY_H