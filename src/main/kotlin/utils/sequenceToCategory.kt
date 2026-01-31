package utils

import models.Category

fun sequenceToCategory(
    sequence: String
): Category {
    return when {
        sequence in JavaClassification.keywords -> Category.KEYWORD
        sequence in JavaClassification.operators -> Category.OPERATOR
        sequence in JavaClassification.punctuation -> Category.PUNCTUATION
        sequence in JavaClassification.standardLibraryClasses -> Category.STANDARD_LIBRARY_CLASS
        isConstant(sequence) -> Category.CONSTANT
        sequence.startsWith("\"") && sequence.endsWith("\"") -> Category.TEXT
        else -> Category.IDENTIFIER
    }
}

fun isConstant(sequence: String): Boolean {
    if (sequence.isEmpty()) return false
    
    var hasDot = false
    for (char in sequence) {
        if (char == '.' && !hasDot) {
            hasDot = true
        } else if (!char.isDigit()) {
            return false
        } else {
            false
        }
    }
    return true
}