

#include <cstdio>
#include <cstdlib>

static char* read_file_to_char_ptr(const char *filename) {
    FILE *file = fopen(filename, "rb");
    if (file == nullptr) {
        perror("Failed to open file");
        return nullptr;
    }
    fseek(file, 0, SEEK_END);
    const long file_size = ftell(file);
    rewind(file); // Move pointer back to the beginning

    if (file_size < 0) {
        fclose(file);
        return nullptr;
    }
    auto *buffer = static_cast<char*>(malloc(file_size + 1));
    if (buffer == nullptr) {
        perror("Memory allocation failed");
        fclose(file);
        return nullptr;
    }
    size_t bytes_read = fread(buffer, 1, file_size, file);
    buffer[bytes_read] = '\0';
    fclose(file);
    return buffer;
}
