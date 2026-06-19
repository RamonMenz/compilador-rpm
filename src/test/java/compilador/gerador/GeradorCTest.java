package compilador.gerador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import compilador.ast.NoPrograma;
import compilador.lexer.Lexer;
import compilador.lexer.Token;
import compilador.parser.Parser;
import compilador.semantico.AnalisadorSemantico;

public class GeradorCTest {

    @AfterEach
    void limparPastaOutGerada() throws IOException {
        Path arquivo = Path.of("out", "script.c");
        Files.deleteIfExists(arquivo);
    }

    private String gerar(String codigo) {
        List<Token> tokens = new Lexer(codigo).tokenizar();
        NoPrograma programa = new Parser(tokens).parsePrograma();
        new AnalisadorSemantico().analisar(programa);
        return new GeradorC().gerar(programa);
    }

    @Test
    void deveIncluirCabecalhosObrigatorios() {
        String codigoC = gerar("inteiro x = 10;\n");

        assertTrue(codigoC.contains("#include <stdio.h>"));
        assertTrue(codigoC.contains("#include <math.h>"));
        assertTrue(codigoC.contains("#include <stdbool.h>"));
    }

    @Test
    void deveEnvelopaCodigoDentroDeIntMain() {
        String codigoC = gerar("inteiro x = 10;\n");

        assertTrue(codigoC.contains("int main() {"));
        assertTrue(codigoC.contains("return 0;"));
    }

    @Test
    void deveMapearTiposPrimitivosParaTiposC() {
        String codigoC = gerar(
                "inteiro a = 1;\nreal b = 1.5;\nlogico c = verdadeiro;\ntexto d = \"oi\";\n");

        assertTrue(codigoC.contains("int a = 1;"));
        assertTrue(codigoC.contains("float b = 1.5f;"));
        assertTrue(codigoC.contains("bool c = true;"));
        assertTrue(codigoC.contains("char d[256] = \"oi\";"));
    }

    @Test
    void deveTraduzirPotenciaParaChamadaDePow() {
        String codigoC = gerar("inteiro x = 2 ^ 3;\n");
        assertTrue(codigoC.contains("pow(2, 3)"));
    }

    @Test
    void deveTraduzirDivisaoInteiraComCastExplicito() {
        String codigoC = gerar("inteiro x = 7 // 2;\n");
        assertTrue(codigoC.contains("((int)(7) / (int)(2))"));
    }

    @Test
    void deveUsarFmodQuandoModuloEnvolveOperandoReal() {
        String codigoC = gerar("real x = 7.0 % 2.0;\n");
        assertTrue(codigoC.contains("fmod("));
    }

    @Test
    void deveUsarOperadorPercentualQuandoModuloEhEntreInteiros() {
        String codigoC = gerar("inteiro x = 7 % 2;\n");
        assertTrue(codigoC.contains("(7 % 2)"));
    }

    @Test
    void deveMapearEscrevaParaPrintfComFormatadorCorreto() {
        String codigoC = gerar(
                "inteiro a = 1;\nreal b = 1.5;\ntexto c = \"oi\";\nlogico d = verdadeiro;\n" +
                "escreva(a);\nescreva(b);\nescreva(c);\nescreva(d);\n");

        assertTrue(codigoC.contains("printf(\"%d\\n\", a);"));
        assertTrue(codigoC.contains("printf(\"%f\\n\", b);"));
        assertTrue(codigoC.contains("printf(\"%s\\n\", c);"));
        assertTrue(codigoC.contains("printf(\"%d\\n\", d);"));
    }

    @Test
    void deveMapearLeiaParaScanfComFormatadorCorreto() {
        String codigoC = gerar("inteiro a = 0;\nleia(a);\n");
        assertTrue(codigoC.contains("scanf(\"%d\", &a);"));
    }

    @Test
    void deveTraduzirEstruturasDeControleParaIfWhile() {
        String codigoC = gerar(
                "inteiro x = 10;\nenquanto (x > 0) {\n    x = x - 1;\n}\nse (x == 0) {\n    escreva(x);\n}\n");

        assertTrue(codigoC.contains("while ((x > 0)) {"));
        assertTrue(codigoC.contains("if ((x == 0)) {"));
    }

    @Test
    void resolverArquivoSaidaDeveCriarPastaOutEUsarNomeDoArquivoFonteComExtensaoC() throws IOException {
        Path caminho = GeradorC.resolverArquivoSaida(Path.of("script.mz"));

        assertEquals(Path.of("out", "script.c"), caminho);
        assertTrue(Files.isDirectory(Path.of("out")));
    }
}
