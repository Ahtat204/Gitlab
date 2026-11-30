//
// Created by ahtat204 on 11/30/26.
//


#include "languageRegistry.h"

#include "languageEntry.h"


LanguageRegistry& LanguageRegistry::instance()
{
    static LanguageRegistry registry;
    return registry;
}

LanguageEntry*  LanguageRegistry::get(int lang_id)
{
    if (lang_id < 0 || static_cast<size_t>(lang_id) >= entries.size()) {
        return nullptr;
    }
    return &entries[lang_id];
}

void  LanguageRegistry::clear()
{
    for (auto &entry : entries) {
        entry.compiled_query.reset();
    }
}
