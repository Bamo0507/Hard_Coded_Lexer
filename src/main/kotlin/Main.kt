import models.Token
import models.TokenId
import utils.JavaClassification
import utils.SymbolRegistry
import utils.tokenizeWithSymbolTable
import java.io.File
import models.SymbolId
import models.KeywordId

private fun peek(input: String, index: Int): Char? {
    val next = index + 1
    return if (next < input.length) input[next] else null
}

private fun isAllDigits(sb: StringBuilder): Boolean {
    if (sb.isEmpty()) return false
    for (ch in sb.toString()) {
        if (!ch.isDigit()) return false
    }
    return true
}

fun main() {
    val operatorSet = JavaClassification.operators.toSet()
    val punctuationSet = JavaClassification.punctuation.toSet()

    val fileContent = File("src/main/kotlin/io/PotionBrewer.txt").readText()

    var currentLine = 1
    var currentColumn = 1

    // Index for lookahead
    var index = 0

    val currentToken = StringBuilder()

    var tokenStart = 1

    // Clean current token, and if there's anything, process it
    fun flushCurrentToken() {
        if (currentToken.isNotEmpty()) {
            processToken(
                tokenString = currentToken.toString(),
                currentPosition = tokenStart,
                currentLine = currentLine
            )
            currentToken.clear()
        }
    }

    while (index < fileContent.length) {
        val char = fileContent[index]

        // Newline found, finish current token and move to next line
        if (char == '\n') {
            flushCurrentToken()
            currentLine++
            currentColumn = 1
            index++
            continue
        }

        // Whitespace, end the current token.
        if (char.isWhitespace()) {
            flushCurrentToken()
            index++
            currentColumn++
            continue
        }

        // read until another " is found, and send token
        if (char == '"') {
            flushCurrentToken()

            val startCol = currentColumn
            
            val (lexeme, nextIndex, consumedColumns) = readStringLiteral(
                input = fileContent,
                startIndex = index,
                startColumn = currentColumn
            )

            processToken(
                tokenString = lexeme,
                currentPosition = startCol,
                currentLine = currentLine
            )

            // Advance index according to how many chars we consumed
            index = nextIndex
            currentColumn += consumedColumns
            continue
        }

        // Comment handling
        if (char == '/' && peek(fileContent, index) == '/') {
            flushCurrentToken()

            // Skip the two slashes
            index += 2
            currentColumn += 2

            // Consume everything until newline
            while (index < fileContent.length && fileContent[index] != '\n') {
                index++
                currentColumn++
            }
            continue
        }

        // Block comment: /*
        if (char == '/' && peek(fileContent, index) == '*') {
            flushCurrentToken()

            // Skip the /*
            index += 2
            currentColumn += 2

            while (index < fileContent.length) {
                val c = fileContent[index]

                // Keep line/column tracking
                if (c == '\n') {
                    currentLine++
                    currentColumn = 1
                    index++
                    continue
                }

                // Detect the closing */
                if (c == '*' && peek(fileContent, index) == '/') {
                    index += 2
                    currentColumn += 2
                    break
                }

                index++
                currentColumn++
            }
            continue
        }

        // Decimal handling
        // treat '.' as part of the same number
        if (char == '.' && currentToken.isNotEmpty() && isAllDigits(currentToken) && peek(fileContent, index)?.isDigit() == true) {
            currentToken.append(char)
            index++
            currentColumn++
            continue
        }

        // Lookahead for 2 operators
        val twoChars = if (index + 1 < fileContent.length) "${fileContent[index]}${fileContent[index + 1]}" else null
        val matches2 = twoChars != null && (twoChars in operatorSet)

        // check if it's just an operator or punctuation
        val oneChar = char.toString()
        val matches1 = (oneChar in operatorSet || oneChar in punctuationSet)

        if (matches2 || matches1) {
            // End previous token
            flushCurrentToken()

            val lexeme = if (matches2) twoChars!! else oneChar

            // emit operator or punctuation
            processToken(
                tokenString = lexeme,
                currentPosition = currentColumn,
                currentLine = currentLine
            )

            val step = if (matches2) 2 else 1
            index += step
            currentColumn += step
            continue
        }

        // If buffer is empty this is the start position
        if (currentToken.isEmpty()) tokenStart = currentColumn

        currentToken.append(char)
        index++
        currentColumn++
    }

    // Emit any remaining token at the end
    flushCurrentToken()

    println("Secuencia Tokens:")
    for (token in SymbolRegistry.tokens) {
        val value = when (val id = token.id) {
            is SymbolId -> id.id
            is KeywordId -> id.value
        }
        println("<${token.category}, ${value}>, Línea: ${token.lineFound}, Posición: ${token.positionFound}")
    }

    println("\nTabla de Símbolos:")
    for (register in SymbolRegistry.symbolTable) {
        println("${register.id}, ${register.value}")
    }
}

private fun readStringLiteral(
    input: String,
    startIndex: Int,
    startColumn: Int
): Triple<String, Int, Int> {
    val sb = StringBuilder()
    var index = startIndex

    // We know the first char is a quote
    sb.append(input[index])
    index++

    while (index < input.length) {
        val char = input[index]
        sb.append(char)
        index++

        // Stop when we find the closing quote
        if (char == '"') break
    }

    val lexeme = sb.toString()
    val nextIndex = index
    val consumedColumns = nextIndex - startIndex
    return Triple(lexeme, nextIndex, consumedColumns)
}

fun processToken(
    tokenString: String,
    currentPosition: Int,
    currentLine: Int
) {
    // retrieve category, id, value
    val lexToken = tokenizeWithSymbolTable(tokenString)

    SymbolRegistry.addToken(
        Token(
            id = lexToken.id,
            category = lexToken.category,
            lineFound = currentLine,
            positionFound = currentPosition
        )
    )
}