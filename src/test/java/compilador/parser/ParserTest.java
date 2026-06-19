package compilador.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import compilador.ast.NoDeclaracao;
import compilador.ast.NoLiteralInt;
import compilador.ast.NoOperacaoBinaria;
import compilador.ast.NoPrograma;
import compilador.ast.NoSe;
import compilador.erros.ErroSintatico;
import compilador.lexer.Lexer;
import compilador.lexer.Token;
import compilador.lexer.TokenType;

public class ParserTest {

    private NoPrograma parsear(String codigo) {
        List<Token> tokens = new Lexer(codigo).tokenizar();
        return new Parser(tokens).parsePrograma();
    }

    @Test
    void devRespeitarPrecedenciaDePotenciaSobreMultiplicacaoESoma() {
        NoPrograma programa = parsear("inteiro x = 10 + 5 * 2 ^ 3;");

        NoDeclaracao declaracao = (NoDeclaracao) programa.getComandos().get(0);
        NoOperacaoBinaria soma = assertInstanceOf(NoOperacaoBinaria.class, declaracao.getExpressao());
        assertEquals(TokenType.MAIS, soma.getOperador());
        assertEquals(10, ((NoLiteralInt) soma.getEsquerda()).getValor());

        NoOperacaoBinaria multiplicacao = assertInstanceOf(NoOperacaoBinaria.class, soma.getDireita());
        assertEquals(TokenType.MULT, multiplicacao.getOperador());
        assertEquals(5, ((NoLiteralInt) multiplicacao.getEsquerda()).getValor());

        NoOperacaoBinaria potencia = assertInstanceOf(NoOperacaoBinaria.class, multiplicacao.getDireita());
        assertEquals(TokenType.POT, potencia.getOperador());
        assertEquals(2, ((NoLiteralInt) potencia.getEsquerda()).getValor());
        assertEquals(3, ((NoLiteralInt) potencia.getDireita()).getValor());
    }

    @Test
    void deveMontarComandoSeComBlocoSenaoOpcional() {
        NoPrograma programa = parsear("se (1 > 0) { escreva(1); }");

        NoSe noSe = (NoSe) programa.getComandos().get(0);
        assertEquals(1, noSe.getBlocoSe().getComandos().size());
        assertNull(noSe.getBlocoSenao());
    }

    @Test
    void deveMontarComandoSeComBlocoSenao() {
        NoPrograma programa = parsear("se (1 > 0) { escreva(1); } senao { escreva(2); }");

        NoSe noSe = (NoSe) programa.getComandos().get(0);
        assertEquals(1, noSe.getBlocoSenao().getComandos().size());
    }

    @Test
    void deveAceitarListaDeComandosVaziaDentroDeUmBloco() {
        NoPrograma programa = parsear("enquanto (1 > 0) { }");
        assertEquals(1, programa.getComandos().size());
    }

    @Test
    void deveLancarErroSintaticoQuandoFaltaParenteseDeFechamento() {
        assertThrows(ErroSintatico.class, () -> parsear("se (1 > 0 { escreva(1); }"));
    }

    @Test
    void deveLancarErroSintaticoQuandoFaltaChaveDeFechamento() {
        assertThrows(ErroSintatico.class, () -> parsear("se (1 > 0) { escreva(1); "));
    }

    @Test
    void deveLancarErroSintaticoQuandoFaltaPontoEVirgula() {
        assertThrows(ErroSintatico.class, () -> parsear("inteiro x = 10"));
    }

    @Test
    void deveLancarErroSintaticoParaComandoDesconhecido() {
        assertThrows(ErroSintatico.class, () -> parsear("+ 1;"));
    }

    @Test
    void paraTextoDeveGerarRepresentacaoHierarquicaIndentadaDaAst() {
        NoPrograma programa = parsear("inteiro x = 1 + 2;");
        String texto = programa.paraTexto();

        assertTrue(texto.contains("Programa"));
        assertTrue(texto.contains("Declaracao(INTEIRO x)"));
        assertTrue(texto.contains("OperacaoBinaria(+)"));
        assertTrue(texto.contains("  LiteralInt(1)"));
    }
}
