//
// Created by ahtat204 on 11/29/26.
//

#include <iostream>
#include <string_view>

#define LOG_TAG "TreeSitterJNI"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

inline bool startsWith(std::string_view str, std::string_view prefix);
int mapCaptureToTokenId(const char *name, const uint32_t len);
char *read_file_to_char_ptr(const char *filename);