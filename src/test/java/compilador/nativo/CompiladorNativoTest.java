package compilador.nativo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class CompiladorNativoTest {

    @TempDir
    Path diretorioTemporario;

    @AfterEach
    void limparPastaOutGerada() throws IOException {
        Path pastaOut = Path.of("out");
        if (Files.isDirectory(pastaOut)) {
            try (var arquivos = Files.list(pastaOut)) {
                for (Path arquivo : arquivos.toList()) {
                    if (arquivo.getFileName().toString().startsWith("script")) {
                        Files.deleteIfExists(arquivo);
                    }
                }
            }
        }
    }

    private static boolean gccDisponivel() {
        try {
            Process processo = new ProcessBuilder("gcc", "--version").start();
            return processo.waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    @Test
    void deveAdicionarExtensaoExeNoWindows() {
        String nome = CompiladorNativo.resolverNomeExecutavel(Path.of("script.mz"), "Windows 10");
        assertEquals("script.exe", nome);
    }

    @Test
    void naoDeveAdicionarExtensaoNoLinux() {
        String nome = CompiladorNativo.resolverNomeExecutavel(Path.of("script.mz"), "Linux");
        assertEquals("script", nome);
    }

    @Test
    void naoDeveAdicionarExtensaoNoMac() {
        String nome = CompiladorNativo.resolverNomeExecutavel(Path.of("script.mz"), "Mac OS X");
        assertEquals("script", nome);
    }

    @Test
    void deveLidarComArquivoFonteSemExtensao() {
        String nome = CompiladorNativo.resolverNomeExecutavel(Path.of("script"), "Linux");
        assertEquals("script", nome);
    }

    @Test
    void deveExtrairApenasONomeDoArquivoIgnorandoODiretorio() {
        String nome = CompiladorNativo.resolverNomeExecutavel(Path.of("examples/programa.mz"), "Linux");
        assertEquals("programa", nome);
    }

    @Test
    void deveIdentificarSistemaOperacionalWindowsIndependenteDeCaixa() {
        assertTrue(CompiladorNativo.ehWindows("Windows 11"));
        assertTrue(CompiladorNativo.ehWindows("WINDOWS"));
        assertFalse(CompiladorNativo.ehWindows("Linux"));
        assertFalse(CompiladorNativo.ehWindows("Mac OS X"));
    }

    @Test
    void deveMontarComandoDoGccComFlagDeBibliotecaMatematica() {
        List<String> comando = CompiladorNativo.montarComando("programa_gerado.c", "programa.exe");
        assertEquals(List.of("gcc", "programa_gerado.c", "-o", "programa.exe", "-lm"), comando);
    }

    @Test
    void resolverCaminhoExecutavelDeveCriarPastaOutEColocarOExecutavelDentroDela() throws IOException {
        Path caminho = CompiladorNativo.resolverCaminhoExecutavel(Path.of("script.mz"), "Linux");

        assertEquals(Path.of("out", "script"), caminho);
        assertTrue(Files.isDirectory(Path.of("out")));
    }

    @Test
    void resolverCaminhoExecutavelDeveUsarExtensaoExeNoWindowsDentroDeOut() throws IOException {
        Path caminho = CompiladorNativo.resolverCaminhoExecutavel(Path.of("script.mz"), "Windows 10");

        assertEquals(Path.of("out", "script.exe"), caminho);
    }

    @Test
    void deveCompilarComSucessoQuandoCodigoCEhValido() throws IOException, InterruptedException {
        assumeTrue(gccDisponivel(), "GCC nao esta instalado neste ambiente, teste de integracao ignorado");

        Path arquivoC = diretorioTemporario.resolve("valido.c");
        Files.writeString(arquivoC, "#include <stdio.h>\nint main() { printf(\"ok\"); return 0; }\n");
        Path executavel = diretorioTemporario.resolve("valido_bin");

        ResultadoCompilacaoNativa resultado = CompiladorNativo.compilar(
                arquivoC.toString(), executavel.toString());

        assertTrue(resultado.sucesso());
        assertTrue(Files.exists(executavel) || Files.exists(Path.of(executavel + ".exe")));
    }

    @Test
    void deveFalharQuandoCodigoCTemErroDeSintaxe() throws IOException, InterruptedException {
        assumeTrue(gccDisponivel(), "GCC nao esta instalado neste ambiente, teste de integracao ignorado");

        Path arquivoC = diretorioTemporario.resolve("invalido.c");
        Files.writeString(arquivoC, "int main( { isso nao compila )\n");
        Path executavel = diretorioTemporario.resolve("invalido_bin");

        ResultadoCompilacaoNativa resultado = CompiladorNativo.compilar(
                arquivoC.toString(), executavel.toString());

        assertFalse(resultado.sucesso());
        assertFalse(resultado.saidaErro().isBlank());
    }
}
