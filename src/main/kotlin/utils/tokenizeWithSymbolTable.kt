package utils

import models.KeywordId
import models.LexicalToken
import models.SymbolId
import utils.SymbolRegistry
import utils.sequenceToCategory
import utils.JavaClassification

fun tokenizeWithSymbolTable(
    sequence: String
): LexicalToken {
    // check sequence category
    val category = sequenceToCategory(sequence)

    // sequence id
    val isSequenceKeyWord = sequence in JavaClassification.keywords
    val id = if (isSequenceKeyWord) {
        KeywordId(sequence)
    } else {
        SymbolId(SymbolRegistry.consult(sequence))
    }

    return LexicalToken(
        category = category,
        id = id,
        value = if (isSequenceKeyWord) null else sequence
    )
}
