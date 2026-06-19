package compilador.nativo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CompiladorNativo {

    private static final Path PASTA_SAIDA = Path.of("out");

    private CompiladorNativo() {
    }

    public static String resolverNomeExecutavel(Path arquivoFonte, String nomeSistemaOperacional) {
        String nomeBase = arquivoFonte.getFileName().toString();
        int indicePonto = nomeBase.lastIndexOf('.');
        if (indicePonto > 0) {
            nomeBase = nomeBase.substring(0, indicePonto);
        }
        return ehWindows(nomeSistemaOperacional) ? nomeBase + ".exe" : nomeBase;
    }

    public static Path resolverCaminhoExecutavel(Path arquivoFonte, String nomeSistemaOperacional)
            throws IOException {
        Files.createDirectories(PASTA_SAIDA);
        return PASTA_SAIDA.resolve(resolverNomeExecutavel(arquivoFonte, nomeSistemaOperacional));
    }

    public static boolean ehWindows(String nomeSistemaOperacional) {
        return nomeSistemaOperacional != null && nomeSistemaOperacional.toLowerCase().contains("win");
    }

    public static List<String> montarComando(String arquivoC, String nomeExecutavel) {
        return List.of("gcc", arquivoC, "-o", nomeExecutavel, "-lm");
    }

    public static ResultadoCompilacaoNativa compilar(String arquivoC, String nomeExecutavel)
            throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(montarComando(arquivoC, nomeExecutavel));
        Process processo = processBuilder.start();

        String saidaPadrao = lerStream(processo.getInputStream());
        String saidaErro = lerStream(processo.getErrorStream());
        int codigoSaida = processo.waitFor();

        return new ResultadoCompilacaoNativa(codigoSaida == 0, saidaPadrao, saidaErro);
    }

    private static String lerStream(InputStream stream) throws IOException {
        StringBuilder conteudo = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                conteudo.append(linha).append(System.lineSeparator());
            }
        }
        return conteudo.toString();
    }
}
