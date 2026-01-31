package models

enum class Category(
    val lexeme: String
) {
    IDENTIFIER("identifier"),
    KEYWORD("keyword"),
    OPERATOR("operator"),
    PUNCTUATION("punctuation"),
    STANDARD_LIBRARY_CLASS("standard_library_class"),
    CONSTANT("constant"),
    TEXT("text")
}
