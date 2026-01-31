package models

data class Token(
    val id: TokenId,
    val category: Category,
    val lineFound: Int,
    val positionFound: Int,
)
