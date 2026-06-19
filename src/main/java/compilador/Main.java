package compilador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import compilador.ast.NoPrograma;
import compilador.erros.ErroLexico;
import compilador.erros.ErroSemantico;
import compilador.erros.ErroSintatico;
import compilador.gerador.GeradorC;
import compilador.ide.IDE;
import compilador.lexer.Lexer;
import compilador.lexer.Token;
import compilador.nativo.CompiladorNativo;
import compilador.nativo.ResultadoCompilacaoNativa;
import compilador.parser.Parser;
import compilador.semantico.AnalisadorSemantico;
import compilador.util.TerminalColors;

public class Main {
    private static final String EXTENSAO_FONTE = ".mz";

    public static void main(String[] args) {
        if (args.length < 1) {
            javax.swing.SwingUtilities.invokeLater(() -> new IDE().setVisible(true));
            return;
        }

        Path arquivoFonte = Path.of(args[0]);

        if (!arquivoFonte.toString().endsWith(EXTENSAO_FONTE)) {
            System.out.println(TerminalColors.AMARELO + "Uso: java Main <arquivo.mz>" + TerminalColors.RESET);
            return;
        }

        try {
            System.out.println(TerminalColors.CIANO + "Compilando '" + arquivoFonte + "'..." + TerminalColors.RESET);

            String codigoFonte = Files.readString(arquivoFonte);

            Lexer lexer = new Lexer(codigoFonte);
            List<Token> tokens = lexer.tokenizar();

            Parser parser = new Parser(tokens);
            NoPrograma programa = parser.parsePrograma();

            AnalisadorSemantico analisador = new AnalisadorSemantico();
            analisador.analisar(programa);

            GeradorC gerador = new GeradorC();
            String codigoC = gerador.gerar(programa);
            Path arquivoSaida = GeradorC.resolverArquivoSaida(arquivoFonte);
            Files.writeString(arquivoSaida, codigoC);

            System.out.println(TerminalColors.VERDE
                    + "[OK] Sucesso! Código transpilado para " + arquivoSaida.toAbsolutePath()
                    + TerminalColors.RESET);

            compilarBinarioNativo(arquivoFonte, arquivoSaida);
        } catch (IOException e) {
            System.out.println(TerminalColors.VERMELHO
                    + "Erro ao ler o arquivo '" + arquivoFonte + "': " + e.getMessage()
                    + TerminalColors.RESET);
        } catch (ErroLexico | ErroSintatico | ErroSemantico e) {
            System.out.println(TerminalColors.VERMELHO + e.getMessage() + TerminalColors.RESET);
        }
    }

    private static void compilarBinarioNativo(Path arquivoFonte, Path arquivoC) {
        try {
            Path executavel = CompiladorNativo.resolverCaminhoExecutavel(arquivoFonte, System.getProperty("os.name"));
            ResultadoCompilacaoNativa resultado = CompiladorNativo.compilar(arquivoC.toString(), executavel.toString());

            if (resultado.sucesso()) {
                System.out.println(TerminalColors.VERDE
                        + "[OK] Sucesso! Binário nativo gerado: " + executavel
                        + " (o arquivo " + arquivoC + " foi mantido para depuração)"
                        + TerminalColors.RESET);
            } else {
                System.out.println(TerminalColors.VERMELHO + resultado.saidaErro() + TerminalColors.RESET);
                System.out.println(TerminalColors.VERMELHO
                        + "[Erro Fatal] Falha ao compilar o binário nativo via GCC" + TerminalColors.RESET);
            }
        } catch (IOException e) {
            System.out.println(TerminalColors.AMARELO
                    + "[Aviso] GCC não encontrado no sistema. O arquivo .c foi gerado, mas o binário não pode ser criado."
                    + TerminalColors.RESET);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(TerminalColors.AMARELO
                    + "[Aviso] A compilação via GCC foi interrompida." + TerminalColors.RESET);
        }
    }
}
