package utils

import models.SymbolTableRegister
import models.Token

object SymbolRegistry {
    var nextId = 0
    var symbolTable = mutableListOf<SymbolTableRegister>()
    var tokens = mutableListOf<Token>()
    
    fun consult(sequence: String): Int {
        val existingRegister = symbolTable.find { it.value == sequence }
        return if (existingRegister != null) {
            existingRegister.id
        } else {
            val newId = nextId++
            symbolTable.add(SymbolTableRegister(newId, sequence))
            newId
        }
    }
    
    fun addToken(token: Token) {
        tokens.add(token)
    }
}
