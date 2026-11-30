//
// Created by ahtat204 on 11/29/26.
//

#include <iostream>
#include <string_view>
#include <tree_sitter/api.h>
/**
 * @def LOG_TAG
 * @brief Default Android Logcat tag used by the Tree-sitter JNI bridge.
 */
#define LOG_TAG "TreeSitterJNI"

/**
 * @def LOGE(...)
 * @brief Logs an error-level message to Android Logcat under `LOG_TAG`.
 */
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

/**
 * @def LOGI(...)
 * @brief Logs an info-level message to Android Logcat under `LOG_TAG`.
 */
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

/**
 * @def LOGD(...)
 * @brief Logs a debug-level message to Android Logcat under `LOG_TAG`.
 */
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

struct TSQueryDeleter;
/**
 * @brief Checks whether a string view begins with a given prefix.
 *
 * C++17-compatible replacement for `std::string_view::starts_with` (C++20).
 *
 * @param str    The target character sequence to inspect.
 * @param prefix The prefix sequence to match against the start of `str`.
 * @return `true` if `str` is at least as long as `prefix` and starts with `prefix`;
 *         `false` otherwise.
 */
inline bool startsWith(std::string_view str, std::string_view prefix);

/**
 * @brief Maps a Tree-sitter query capture name to a unified semantic token ID.
 *
 * Normalizes language-specific capture names (e.g., `@string.special.key`,
 * `@keyword.return`, `@type.builtin`) by prefix into shared integer IDs consumed
 * by Kotlin's `styleForToken` function. Specific sub-captures are evaluated
 * before general prefixes to preserve precedence.
 *
 * @param name Pointer to the non-null-terminated capture name buffer returned by
 *             `ts_query_capture_name_for_id`.
 * @param len  Byte length of `name`.
 * @return A positive semantic token ID (`1`–`15`) recognized by the UI theme, or
 *         `0` if the capture is unmapped or explicitly ignored (e.g., `@none`).
 */
int mapCaptureToTokenId(const char *name, const uint32_t len);

/**
 * @brief Reads the entire contents of a file into a newly allocated C string.
 *
 * Opens the file in binary/read mode, determines its byte size, allocates a
 * null-terminated buffer, and copies the file contents into memory.
 *
 * @param filename Path to the target file on the filesystem.
 * @return Pointer to a heap-allocated, null-terminated buffer containing the file
 *         contents, or `nullptr` if the file could not be opened or read.
 *
 * @warning Ownership of the returned buffer transfers to the caller, who must
 *          release it with `free()` (or `delete[]`, matching the implementation)
 *          to prevent memory leaks.
 */
char *read_file_to_char_ptr(const char *filename);

using UniqueTSQuery = std::unique_ptr<TSQuery, TSQueryDeleter>;