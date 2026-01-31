package models

sealed class TokenId

data class SymbolId(val id: Int) : TokenId()
data class KeywordId(val value: String) : TokenId()