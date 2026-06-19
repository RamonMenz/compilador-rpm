package compilador.lexer;

public enum TokenType {
    // Tipos primitivos (palavras reservadas de declaração)
    INTEIRO, REAL, TEXTO, LOGICO,

    // Palavras reservadas de comando
    SE, SENAO, ENQUANTO, PARA, LEIA, ESCREVA,

    // Literais
    NUM_INT, NUM_REAL, TEXTO_LITERAL, VERDADEIRO, FALSO, ID,

    // Operadores relacionais
    IGUAL_IGUAL, DIFERENTE, MAIOR, MENOR, MAIOR_IGUAL, MENOR_IGUAL,

    // Operadores aritméticos
    MAIS, MENOS, MULT, DIV, DIV_INTEIRA, MOD, POT,

    // Atribuição
    IGUAL,

    // Delimitadores
    ABRE_PAREN, FECHA_PAREN, ABRE_CHAVE, FECHA_CHAVE, PONTO_VIRGULA,

    // Fim de arquivo
    EOF
}
