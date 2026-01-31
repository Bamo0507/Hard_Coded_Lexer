package utils

object JavaClassification {
    val keywords = listOf(
        "public",
        "class",
        "static",
        "final",
        "private",
        "void",
        "int",
        "double",
        "String",
        "if",
        "else",
        "int",
        "double",
        "boolean",
        "char",
        "byte",
        "short",
        "long",
        "float",
        "new",
        "this",
    )

    val operators = listOf(
        "=", "+", "-", "*", "/", "%", "++", "--", "+=", "-=", "*=", "/=", "%=", "==", "!=", "<", ">", "<=", ">=", "&&", "||", "!", "?:", "instanceof"
    )

    val punctuation = listOf(
        ";", ",", ".", "(", ")", "{", "}", "[", "]", "\""
    )

    val standardLibraryClasses = listOf(
        "System",
        "Math"
    )
}