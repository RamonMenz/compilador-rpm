package compilador.semantico;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import compilador.ast.NoPrograma;
import compilador.erros.ErroSemantico;
import compilador.lexer.Lexer;
import compilador.lexer.Token;
import compilador.parser.Parser;

public class SemanticoTest {

    private void analisar(String codigo) {
        List<Token> tokens = new Lexer(codigo).tokenizar();
        NoPrograma programa = new Parser(tokens).parsePrograma();
        new AnalisadorSemantico().analisar(programa);
    }

    private String analisarEObterTabela(String codigo) {
        List<Token> tokens = new Lexer(codigo).tokenizar();
        NoPrograma programa = new Parser(tokens).parsePrograma();
        AnalisadorSemantico analisador = new AnalisadorSemantico();
        analisador.analisar(programa);
        return analisador.obterTabelaSimbolosFormatada();
    }

    @Test
    void deveAceitarCodigoComDeclaracoesCondicoesELacosValidos() {
        assertDoesNotThrow(() -> analisar(
                "inteiro x = 10;\n" +
                "real y = 2.5;\n" +
                "logico ativo = verdadeiro;\n" +
                "texto nome = \"compilador\";\n" +
                "enquanto (x > 0) {\n" +
                "    inteiro z = x + 1;\n" +
                "    x = x - 1;\n" +
                "    escreva(z);\n" +
                "}\n" +
                "se (y > 1.0) {\n" +
                "    escreva(nome);\n" +
                "} senao {\n" +
                "    escreva(ativo);\n" +
                "}\n"));
    }

    @Test
    void deveLancarErroParaVariavelNaoDeclarada() {
        assertThrows(ErroSemantico.class, () -> analisar("inteiro x = 10;\ny = 20;\n"));
    }

    @Test
    void deveLancarErroParaDeclaracaoDuplicadaNoMesmoEscopo() {
        assertThrows(ErroSemantico.class, () -> analisar("inteiro x = 10;\ninteiro x = 20;\n"));
    }

    @Test
    void deveLancarErroParaAtribuicaoDeTextoEmVariavelInteira() {
        assertThrows(ErroSemantico.class, () -> analisar("inteiro x = 10;\nx = \"teste\";\n"));
    }

    @Test
    void deveLancarErroParaAtribuicaoDeTextoEmVariavelLogica() {
        assertThrows(ErroSemantico.class, () -> analisar("logico ativo = verdadeiro;\nativo = \"sim\";\n"));
    }

    @Test
    void deveAceitarPromocaoDeInteiroParaReal() {
        assertDoesNotThrow(() -> analisar("real x = 10;\n"));
    }

    @Test
    void deveLancarErroQuandoCondicaoDoSeNaoResolveParaLogico() {
        assertThrows(ErroSemantico.class, () -> analisar("inteiro x = 10;\nse (x) {\n    escreva(x);\n}\n"));
    }

    @Test
    void deveLancarErroQuandoCondicaoDoEnquantoNaoResolveParaLogico() {
        assertThrows(ErroSemantico.class, () -> analisar("inteiro x = 10;\nenquanto (x) {\n    x = x - 1;\n}\n"));
    }

    @Test
    void naoDevePermitirQueVariavelDeBlocoVazeParaForaDoEscopo() {
        assertThrows(ErroSemantico.class, () -> analisar(
                "se (verdadeiro) {\n    inteiro x = 10;\n}\nescreva(x);\n"));
    }

    @Test
    void devePermitirVariaveisComMesmoNomeEmEscoposDiferentes() {
        assertDoesNotThrow(() -> analisar(
                "inteiro x = 1;\nse (verdadeiro) {\n    inteiro x = 2;\n    escreva(x);\n}\nescreva(x);\n"));
    }

    @Test
    void deveLancarErroParaOperacaoAritmeticaComOperandoTexto() {
        assertThrows(ErroSemantico.class, () -> analisar("texto nome = \"a\";\ninteiro x = nome + 1;\n"));
    }

    @Test
    void obterTabelaSimbolosFormatadaDeveListarVariaveisDoEscopoGlobalComTipoELinha() {
        String tabela = analisarEObterTabela("inteiro x = 10;\nreal y = 2.5;\n");
        assertEquals("x : INTEIRO (linha 1)\ny : REAL (linha 2)", tabela);
    }

    @Test
    void obterTabelaSimbolosFormatadaDeveIndicarQuandoNaoHaVariaveis() {
        String tabela = analisarEObterTabela("escreva(1);\n");
        assertEquals("(nenhuma variável declarada)", tabela);
    }
}
