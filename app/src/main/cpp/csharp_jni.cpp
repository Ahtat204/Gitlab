
#include <jni.h>
#include <format>
#include <vector>
#include <android/log.h>
#include "utils.h"
#include "tree_sitter/parser.h"
#include "tree_sitter/api.h"


const  std::string CSHARP_HIGHLIGHT_QUERY="(identifier) @variable\n"
                                       "\n"
                                       ";; Methods\n"
                                       "\n"
                                       R"((method_declaration name: (identifier) @function)
)"
                                       "(local_function_statement name: (identifier) @function)\n"
                                       "\n"
                                       ";; Types\n"
                                       "\n"
                                       "(interface_declaration name: (identifier) @type)\n"
                                       "(class_declaration name: (identifier) @type)\n"
                                       "(enum_declaration name: (identifier) @type)\n"
                                       "(struct_declaration (identifier) @type)\n"
                                       "(record_declaration (identifier) @type)\n"
                                       "(namespace_declaration name: (identifier) @module)\n"
                                       "\n"
                                       "(generic_name (identifier) @type)\n"
                                       "(type_parameter (identifier) @property.definition)\n"
                                       "(parameter type: (identifier) @type)\n"
                                       "(type_argument_list (identifier) @type)\n"
                                       "(as_expression right: (identifier) @type)\n"
                                       "(is_expression right: (identifier) @type)\n"
                                       "\n"
                                       "(constructor_declaration name: (identifier) @constructor)\n"
                                       "(destructor_declaration name: (identifier) @constructor)\n"
                                       "\n"
                                       "(_ type: (identifier) @type)\n"
                                       "\n"
                                       "(base_list (identifier) @type)\n"
                                       "\n"
                                       "(predefined_type) @type.builtin\n"
                                       "\n"
                                       ";; Enum\n"
                                       "(enum_member_declaration (identifier) @property.definition)\n"
                                       "\n"
                                       ";; Literals\n"
                                       "\n"
                                       "[\n"
                                       "  (real_literal)\n"
                                       "  (integer_literal)\n"
                                       "] @number\n"
                                       "\n"
                                       "[\n"
                                       "  (character_literal)\n"
                                       "  (string_literal)\n"
                                       "  (raw_string_literal)\n"
                                       "  (verbatim_string_literal)\n"
                                       "  (interpolated_string_expression)\n"
                                       "  (interpolation_start)\n"
                                       "  (interpolation_quote)\n"
                                       " ] @string\n"
                                       "\n"
                                       "(escape_sequence) @string.escape\n"
                                       "\n"
                                       "[\n"
                                       "  (boolean_literal)\n"
                                       "  (null_literal)\n"
                                       "] @constant.builtin\n"
                                       "\n"
                                       ";; Comments\n"
                                       "\n"
                                       "(comment) @comment\n"
                                       "\n"
                                       ";; Tokens\n"
                                       "\n"
                                       "[\n"
                                       "  \";\"\n"
                                       "  \".\"\n"
                                       "  \",\"\n"
                                       "] @punctuation.delimiter\n"
                                       "\n"
                                       "[\n"
                                       "  \"--\"\n"
                                       "  \"-\"\n"
                                       "  \"-=\"\n"
                                       "  \"&\"\n"
                                       "  \"&=\"\n"
                                       "  \"&&\"\n"
                                       "  \"+\"\n"
                                       "  \"++\"\n"
                                       "  \"+=\"\n"
                                       "  \"<\"\n"
                                       "  \"<=\"\n"
                                       "  \"<<\"\n"
                                       "  \"<<=\"\n"
                                       "  \"=\"\n"
                                       "  \"==\"\n"
                                       "  \"!\"\n"
                                       "  \"!=\"\n"
                                       "  \"=>\"\n"
                                       "  \">\"\n"
                                       "  \">=\"\n"
                                       "  \">>\"\n"
                                       "  \">>=\"\n"
                                       "  \">>>\"\n"
                                       "  \">>>=\"\n"
                                       "  \"|\"\n"
                                       "  \"|=\"\n"
                                       "  \"||\"\n"
                                       "  \"?\"\n"
                                       "  \"??\"\n"
                                       "  \"??=\"\n"
                                       "  \"^\"\n"
                                       "  \"^=\"\n"
                                       "  \"~\"\n"
                                       "  \"*\"\n"
                                       "  \"*=\"\n"
                                       "  \"/\"\n"
                                       "  \"/=\"\n"
                                       "  \"%\"\n"
                                       "  \"%=\"\n"
                                       "  \":\"\n"
                                       "  \"..\"\n"
                                       "] @operator\n"
                                       "\n"
                                       "[\n"
                                       "  \"(\"\n"
                                       "  \")\"\n"
                                       "  \"[\"\n"
                                       "  \"]\"\n"
                                       "  \"{\"\n"
                                       "  \"}\"\n"
                                       "  (interpolation_brace)\n"
                                       "]  @punctuation.bracket\n"
                                       "\n"
                                       ";; Keywords\n"
                                       "\n"
                                       "[\n"
                                       "  (modifier)\n"
                                       "  \"this\"\n"
                                       "  (implicit_type)\n"
                                       "] @keyword\n"
                                       "\n"
                                       "[\n"
                                       "  \"add\"\n"
                                       "  \"alias\"\n"
                                       "  \"as\"\n"
                                       "  \"base\"\n"
                                       "  \"break\"\n"
                                       "  \"case\"\n"
                                       "  \"catch\"\n"
                                       "  \"checked\"\n"
                                       "  \"class\"\n"
                                       "  \"continue\"\n"
                                       "  \"default\"\n"
                                       "  \"delegate\"\n"
                                       "  \"do\"\n"
                                       "  \"else\"\n"
                                       "  \"enum\"\n"
                                       "  \"event\"\n"
                                       "  \"explicit\"\n"
                                       "  \"extern\"\n"
                                       "  \"finally\"\n"
                                       "  \"for\"\n"
                                       "  \"foreach\"\n"
                                       "  \"global\"\n"
                                       "  \"goto\"\n"
                                       "  \"if\"\n"
                                       "  \"implicit\"\n"
                                       "  \"interface\"\n"
                                       "  \"is\"\n"
                                       "  \"lock\"\n"
                                       "  \"namespace\"\n"
                                       "  \"notnull\"\n"
                                       "  \"operator\"\n"
                                       "  \"params\"\n"
                                       "  \"return\"\n"
                                       "  \"remove\"\n"
                                       "  \"sizeof\"\n"
                                       "  \"stackalloc\"\n"
                                       "  \"static\"\n"
                                       "  \"struct\"\n"
                                       "  \"switch\"\n"
                                       "  \"throw\"\n"
                                       "  \"try\"\n"
                                       "  \"typeof\"\n"
                                       "  \"unchecked\"\n"
                                       "  \"using\"\n"
                                       "  \"while\"\n"
                                       "  \"new\"\n"
                                       "  \"await\"\n"
                                       "  \"in\"\n"
                                       "  \"yield\"\n"
                                       "  \"get\"\n"
                                       "  \"set\"\n"
                                       "  \"when\"\n"
                                       "  \"out\"\n"
                                       "  \"ref\"\n"
                                       "  \"from\"\n"
                                       "  \"where\"\n"
                                       "  \"select\"\n"
                                       "  \"record\"\n"
                                       "  \"init\"\n"
                                       "  \"with\"\n"
                                       "  \"let\"\n"
                                       "  \"unsafe\"\n"
                                       "] @keyword\n"
                                       "\n"
                                       ";; File-based app directives (#!, #:package Name@Version, #:property Name=Value, ...)\n"
                                       "\n"
                                       "(shebang_directive) @keyword\n"
                                       "(ignored_directive \"#:\" @keyword)\n"
                                       "(directive_kind) @keyword\n"
                                       "(directive_name) @variable\n"
                                       "(directive_separator) @punctuation.delimiter\n"
                                       "(directive_value) @string\n"
                                       "\n"
                                       ";; Attribute\n"
                                       "\n"
                                       "(attribute name: (identifier) @attribute)\n"
                                       "\n"
                                       ";; Parameters\n"
                                       "\n"
                                       "(parameter\n"
                                       "  name: (identifier) @variable.parameter)\n"
                                       "\n"
                                       ";; Type constraints\n"
                                       "\n"
                                       "(type_parameter_constraints_clause (identifier) @property.definition)\n"
                                       "\n"
                                       ";; Method calls\n"
                                       "\n"
                                       "(invocation_expression (member_access_expression name: (identifier) @function))";

extern "C" const TSLanguage *tree_sitter_c_sharp(void);
extern "C" JNIEXPORT jintArray JNICALL
Java_com_ahtat204_gitlab_presentation_components_language_TreeSitterParser_parseCsharpToSExp(
        JNIEnv *env,
        jobject /* this */,
      jstring sourceCode) {
    LOGD("Entering Cpp Code");
    if (sourceCode == nullptr) {
        LOGE("source code is null");
        return env->NewIntArray(0);
    }

    const char *code = env->GetStringUTFChars(sourceCode, nullptr);
    uint32_t codeLen = static_cast<uint32_t>(strlen(code));

    const TSLanguage *lang = tree_sitter_c_sharp();
    TSParser *parser = ts_parser_new();
    ts_parser_set_language(parser, lang);

    TSTree *tree = ts_parser_parse_string(parser, nullptr, code, codeLen);
    TSNode root = ts_tree_root_node(tree);

    uint32_t errorOffset = 0;
    TSQueryError errorType = TSQueryErrorNone;
    TSQuery *query = ts_query_new(
            lang,
            CSHARP_HIGHLIGHT_QUERY.c_str(),
            static_cast<uint32_t>(strlen(CSHARP_HIGHLIGHT_QUERY.c_str())),
            &errorOffset,
            &errorType
    );

    std::vector<jint> spans;
    LOGD("check if query is not null");
    if (query != nullptr) {
        LOGI(" query is not null");
        TSQueryCursor *cursor = ts_query_cursor_new();
        ts_query_cursor_exec(cursor, query, root);

        TSQueryMatch match;
        uint32_t captureIndex = 0;
        while (ts_query_cursor_next_capture(cursor, &match, &captureIndex)) {
            TSQueryCapture capture = match.captures[captureIndex];
            uint32_t nameLen = 0;
            const char *captureName = ts_query_capture_name_for_id(query, capture.index, &nameLen);

            int tokenId = mapCaptureToTokenId(captureName, nameLen);
            if (tokenId != 0) {
                spans.push_back(static_cast<jint>(ts_node_start_byte(capture.node)));
                spans.push_back(static_cast<jint>(ts_node_end_byte(capture.node)));
                spans.push_back(tokenId);
            }
        }
        ts_query_cursor_delete(cursor);
        ts_query_delete(query);
    }

    ts_tree_delete(tree);
    ts_parser_delete(parser);
    env->ReleaseStringUTFChars(sourceCode, code);

    const auto result = env->NewIntArray(static_cast<jsize>(spans.size()));
    if (!spans.empty()) {
        env->SetIntArrayRegion(result, 0, static_cast<jsize>(spans.size()), spans.data());
    }
    return result;
}
