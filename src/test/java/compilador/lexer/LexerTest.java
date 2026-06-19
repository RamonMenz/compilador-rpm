package compilador.lexer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import compilador.erros.ErroLexico;

public class LexerTest {

    @Test
    void deveReconhecerTiposPrimitivosEPalavrasReservadas() {
        List<Token> tokens = new Lexer("inteiro real texto logico se senao enquanto para leia escreva")
                .tokenizar();

        assertEquals(TokenType.INTEIRO, tokens.get(0).getTipo());
        assertEquals(TokenType.REAL, tokens.get(1).getTipo());
        assertEquals(TokenType.TEXTO, tokens.get(2).getTipo());
        assertEquals(TokenType.LOGICO, tokens.get(3).getTipo());
        assertEquals(TokenType.SE, tokens.get(4).getTipo());
        assertEquals(TokenType.SENAO, tokens.get(5).getTipo());
        assertEquals(TokenType.ENQUANTO, tokens.get(6).getTipo());
        assertEquals(TokenType.PARA, tokens.get(7).getTipo());
        assertEquals(TokenType.LEIA, tokens.get(8).getTipo());
        assertEquals(TokenType.ESCREVA, tokens.get(9).getTipo());
        assertEquals(TokenType.EOF, tokens.get(10).getTipo());
    }

    @Test
    void deveReconhecerLiteraisENumeros() {
        List<Token> tokens = new Lexer("10 3.14 \"ola\" verdadeiro falso x").tokenizar();

        assertEquals(TokenType.NUM_INT, tokens.get(0).getTipo());
        assertEquals("10", tokens.get(0).getValor());

        assertEquals(TokenType.NUM_REAL, tokens.get(1).getTipo());
        assertEquals("3.14", tokens.get(1).getValor());

        assertEquals(TokenType.TEXTO_LITERAL, tokens.get(2).getTipo());
        assertEquals("ola", tokens.get(2).getValor());

        assertEquals(TokenType.VERDADEIRO, tokens.get(3).getTipo());
        assertEquals(TokenType.FALSO, tokens.get(4).getTipo());

        assertEquals(TokenType.ID, tokens.get(5).getTipo());
        assertEquals("x", tokens.get(5).getValor());
    }

    @Test
    void deveReconhecerTodosOsOperadores() {
        List<Token> tokens = new Lexer("+ - * / // % ^ = == != > < >= <=").tokenizar();

        TokenType[] esperados = {
                TokenType.MAIS, TokenType.MENOS, TokenType.MULT, TokenType.DIV, TokenType.DIV_INTEIRA,
                TokenType.MOD, TokenType.POT, TokenType.IGUAL, TokenType.IGUAL_IGUAL, TokenType.DIFERENTE,
                TokenType.MAIOR, TokenType.MENOR, TokenType.MAIOR_IGUAL, TokenType.MENOR_IGUAL
        };

        for (int i = 0; i < esperados.length; i++) {
            assertEquals(esperados[i], tokens.get(i).getTipo());
        }
    }

    @Test
    void deveRegistrarLinhaEColunaCorretamente() {
        List<Token> tokens = new Lexer("inteiro x = 10;\ninteiro y = 20;").tokenizar();

        Token segundaLinha = tokens.stream()
                .filter(t -> t.getTipo() == TokenType.INTEIRO)
                .skip(1)
                .findFirst()
                .orElseThrow();

        assertEquals(2, segundaLinha.getLinha());
        assertEquals(1, segundaLinha.getColuna());
    }

    @Test
    void deveLancarErroLexicoParaTextoNaoTerminado() {
        assertThrows(ErroLexico.class, () -> new Lexer("texto x = \"sem fechamento;").tokenizar());
    }

    @Test
    void deveLancarErroLexicoParaCaractereInvalido() {
        assertThrows(ErroLexico.class, () -> new Lexer("inteiro x = 10 @ 5;").tokenizar());
    }
}
