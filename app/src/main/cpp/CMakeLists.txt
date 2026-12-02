
# For more information about using CMake with Android Studio, read the
# documentation: https://d.android.com/studio/projects/add-native-code.html.
# For more examples on how to use CMake, see https://github.com/android/ndk-samples.

# Sets the minimum CMake version required for this project.
cmake_minimum_required(VERSION 3.22.1)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
#file(READ "${TREESITTER_DIR}/tree-sitter-json/queries/highlights.scm" JSON)
#file(READ "${TREESITTER_DIR}/tree-sitter-c-sharp/queries/highlights.scm" CSHARP)
#configure_file("${CMAKE_CURRENT_SOURCE_DIR}/embedded_queries.hpp.in"                "${CMAKE_CURRENT_BINARY_DIR}/generated/embedded_queries.hpp"@ONLY)
set(TS_LANGUAGES
        "JSON:tree-sitter-json"
        "CSHARP:tree-sitter-c-sharp"
        "DOCKERFILE:tree-sitter-dockerfile"
        "JAVA:tree-sitter-java"
        "GO:tree-sitter-go"
        "PYTHON:tree-sitter-python"
        "YAML:tree-sitter-yaml"
        "TYPESCRIPT:tree-sitter-typescript"
        "PROTO:tree-sitter-proto"
        "SQL:tree-sitter-sql"
        "BASH:tree-sitter-bash"

)

set(GENERATED_HPP "${CMAKE_CURRENT_BINARY_DIR}/generated/embedded_queries.hpp")
file(WRITE "${GENERATED_HPP}" "#pragma once\n#include <string_view>\n\nnamespace ts_queries {\n")

foreach (ENTRY IN LISTS TS_LANGUAGES)
    string(REPLACE ":" ";" ENTRY_LIST "${ENTRY}")
    list(GET ENTRY_LIST 0 LANG_ID)
    list(GET ENTRY_LIST 1 LANG_DIR)

    set(SCM_PATH "${TREESITTER_DIR}/${LANG_DIR}/queries/highlights.scm")
    set_property(DIRECTORY APPEND PROPERTY CMAKE_CONFIGURE_DEPENDS "${SCM_PATH}")

    file(READ "${SCM_PATH}" SCM_CONTENT)
    file(APPEND "${GENERATED_HPP}"
            "    inline constexpr std::string_view ${LANG_ID} = R\"TS_DELIM(${SCM_CONTENT})TS_DELIM\";\n"
    )
endforeach ()

file(APPEND "${GENERATED_HPP}" "} // namespace queries\n")
include(FetchContent)
# Declares the project name. The project name can be accessed via ${ PROJECT_NAME},
# Since this is the top level CMakeLists.txt, the project name is also accessible
# with ${CMAKE_PROJECT_NAME} (both CMake variables are in-sync within the top level
# build script scope).
project("gitlab")

# Creates and names a library, sets it as either STATIC
# or SHARED, and provides the relative paths to its source code.
# You can define multiple libraries, and CMake builds them for you.
# Gradle automatically packages shared libraries with your APK.
#
# In this top level CMakeLists.txt, ${CMAKE_PROJECT_NAME} is used to define
# the target library name; in the sub-module's CMakeLists.txt, ${PROJECT_NAME}
# is preferred for the same purpose.
#
# In order to load a library into your app from Java/Kotlin, you must call
# System.loadLibrary() and pass the name of the library defined here;
# for GameActivity/NativeActivity derived applications, the same library name must be
# used in the AndroidManifest.xml file.
add_library(ts_bridge SHARED
        "${TREESITTER_DIR}/tree-sitter/lib/src/lib.c"

        "${TREESITTER_DIR}/tree-sitter-json/src/parser.c"

        "${TREESITTER_DIR}/tree-sitter-c-sharp/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-c-sharp/src/scanner.c"

        "${TREESITTER_DIR}/tree-sitter-dockerfile/src/scanner.c"
        "${TREESITTER_DIR}/tree-sitter-dockerfile/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-java/src/parser.c"

        "${TREESITTER_DIR}/tree-sitter-go/src/parser.c"

        "${TREESITTER_DIR}/tree-sitter-typescript/typescript/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-typescript/typescript/src/scanner.c"

        "${TREESITTER_DIR}/tree-sitter-python/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-python/src/scanner.c"

        "${TREESITTER_DIR}/tree-sitter-yaml/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-yaml/src/scanner.c"

        "${TREESITTER_DIR}/tree-sitter-proto/src/parser.c"

        "${TREESITTER_DIR}/tree-sitter-sql/src/scanner.c"
        "${TREESITTER_DIR}/tree-sitter-sql/src/parser.c"
        
        "${TREESITTER_DIR}/tree-sitter-bash/src/parser.c"
        "${TREESITTER_DIR}/tree-sitter-bash/src/scanner.c"

        include/utils.h
        src/utils.cpp
        include/jni_parser.h
        src/jni_parser.cpp
        src/languageEntry.cpp
        include/languageEntry.h
        src/languageRegistry.cpp
        include/languageRegistry.h
)
target_link_options(ts_bridge PRIVATE
        "-Wl,-z,max-page-size=16384"
        "-Wl,-z,common-page-size=16384"
)
target_include_directories(ts_bridge PRIVATE
        "${TREESITTER_DIR}/tree-sitter/lib/include"
        "${TREESITTER_DIR}/tree-sitter/lib/src"
        "${TREESITTER_DIR}/tree-sitter-json/src"
        "${TREESITTER_DIR}/tree-sitter-c-sharp/src"
        "${TREESITTER_DIR}/tree-sitter-c-dockerfile/src"
        "${TREESITTER_DIR}/tree-sitter-c-java/src"
        "${TREESITTER_DIR}/tree-sitter-typescript/typescript/src"
        "${TREESITTER_DIR}/tree-sitter-c-go/src"
        "${TREESITTER_DIR}/tree-sitter-python/src"
        "${TREESITTER_DIR}/tree-sitter-yaml/src"
        "${TREESITTER_DIR}/tree-sitter-proto/src"
        "${TREESITTER_DIR}/tree-sitter-sql/src"
        "${TREESITTER_DIR}/tree-sitter-bash/src"
        "include"
        "${CMAKE_CURRENT_BINARY_DIR}/generated"
)
find_library(log-lib log)

# Specifies libraries CMake should link to your target library. You
# can link libraries from various origins, such as libraries defined in this
# build script, prebuilt third-party libraries, or Android system libraries.
target_link_libraries(ts_bridge
        # List libraries link to the target library
        android
        log)
