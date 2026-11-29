//
// Created by ahtat204 on 11/29/26.
//

#include <iostream>
#include <string_view>

#define LOG_TAG "TreeSitterJNI"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
/*
inline char *getEnv(const char *name) {
    if (const char *env_p = std::getenv(name);env_p != nullptr)
    {
        const std::string filePath{env_p};
        std::cout << "environment variable is set : " << filePath << "\n";
    }
        std::cout << "environment variable is not set.\n";
    
}
*/


/*static int mapCaptureToTokenId(const char *name, const uint32_t len) {
    const std::string c{name, len};
    if (c == "string.special.key" || c.rfind("property", 0) == 0 ||
        c.rfind("variable.member", 0) == 0)
        return 1;
    if (c.rfind("string", 0) == 0) return 2;
    if (c.rfind("number", 0) == 0 || c.rfind("float", 0) == 0) return 3;
    if (c.rfind("constant", 0) == 0 || c.rfind("boolean", 0) == 0) return 4;
    if (c.rfind("keyword", 0) == 0) return 5;
    if (c.rfind("type", 0) == 0 || c.rfind("constructor", 0) == 0) return 6;
    if (c.rfind("function", 0) == 0 || c.rfind("method", 0) == 0) return 7;
    if (c.rfind("comment", 0) == 0) return 8;
    return 0;
}*/
bool startsWith(std::string_view str, std::string_view prefix);

int mapCaptureToTokenId(const char *name,const uint32_t len) ;
char* read_file_to_char_ptr(const char *filename);