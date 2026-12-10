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

LanguageEntry*  LanguageRegistry::get(const uint16_t lang_id)
{
    try {
        if (lang_id < 0 || static_cast<size_t>(lang_id) >= entries.size()) {
            return nullptr;
        }
        return &entries.at(lang_id);
    } catch (const std::out_of_range& e) {
        std::cerr << "Caught error: " << e.what() << '\n';
    }
    
}

void  LanguageRegistry::clear()
{
    for (auto &entry : entries) {
        entry.compiled_query.reset();
    }
}
