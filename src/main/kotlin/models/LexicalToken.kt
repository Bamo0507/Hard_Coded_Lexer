package models

data class LexicalToken(
    val category: Category,
    val id: TokenId,
    val value: String?
)