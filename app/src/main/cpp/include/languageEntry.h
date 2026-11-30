//
// Created by ahtat204 on 11/30/26.
//

#ifndef GITLAB_LANGUAGEENTRY_H
#define GITLAB_LANGUAGEENTRY_H
#include <mutex>
#include <string_view>

#include "jni_parser.h"
#include "utils.h"

using UniqueTSQuery = std::unique_ptr<TSQuery, TSQueryDeleter>;
struct  LanguageEntry
{
    const TSLanguage *(*factory)();
    std::string_view scm_source;
    std::once_flag init_flag;
    UniqueTSQuery compiled_query{UniqueTSQuery{}};
    TSQuery *get_or_compile() ;
    LanguageEntry(const TSLanguage *(*f)(), std::string_view scm) noexcept
            : factory(f), scm_source(scm) {}
};


#endif //GITLAB_LANGUAGEENTRY_H