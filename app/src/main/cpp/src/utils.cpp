//
// Created by ahtat204 on 11/29/26.
//
#include "utils.h"

int mapCaptureToTokenId(const char* name, const uint32_t len)
{
    const std::string_view capture(name, len);

    // 1. Check specific sub-captures BEFORE general prefixes
    if (startsWith(capture, "string.special.key") || startsWith(capture, "property")) return 1;
    if (startsWith(capture, "string.escape") || startsWith(capture, "escape")) return 6;
    if (startsWith(capture, "variable.parameter")) return 13;

    // 2. Literals & Constants (shared by JSON & C#)
    if (startsWith(capture, "string")) return 2;
    if (startsWith(capture, "number") || startsWith(capture, "float")) return 3;
    if (startsWith(capture, "boolean")) return 4;
    if (startsWith(capture, "constant.builtin")) return 5;
    // JSON: null, true, false | C#: boolean_literal, null_literal

    // 3. C# / Code Semantics
    if (startsWith(capture, "keyword")) return 7;
    if (startsWith(capture, "type") || startsWith(capture, "constructor")) return 8;
    if (startsWith(capture, "function") || startsWith(capture, "method")) return 9;
    if (startsWith(capture, "comment")) return 10; // shared by JSONC & C#
    if (startsWith(capture, "variable")) return 11;
    if (startsWith(capture, "operator") || startsWith(capture, "punctuation")) return 12;
    if (startsWith(capture, "module") || startsWith(capture, "attribute")) return 14;

    return 0;
}

inline bool startsWith(const std::string_view str, const std::string_view prefix)
{
    return str.size() >= prefix.size() && str.substr(0, prefix.size()) == prefix;
}

char* read_file_to_char_ptr(const char* filename)
{
    FILE* file = fopen(filename, "rb");
    if (file == nullptr)
    {
        perror("Failed to open file");
        return nullptr;
    }
    fseek(file, 0, SEEK_END);
    const long file_size = ftell(file);
    rewind(file); // Move pointer back to the beginning

    if (file_size < 0)
    {
        fclose(file);
        return nullptr;
    }
    auto* buffer = static_cast<char*>(malloc(file_size + 1));
    if (buffer == nullptr)
    {
        perror("Memory allocation failed");
        fclose(file);
        return nullptr;
    }
    size_t bytes_read = fread(buffer, 1, file_size, file);
    buffer[bytes_read] = '\0';
    fclose(file);
    return buffer;
}
