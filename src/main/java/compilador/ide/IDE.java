package compilador.ide;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import compilador.ast.NoPrograma;
import compilador.erros.ErroLexico;
import compilador.erros.ErroSemantico;
import compilador.erros.ErroSintatico;
import compilador.gerador.GeradorC;
import compilador.lexer.Lexer;
import compilador.lexer.Token;
import compilador.nativo.CompiladorNativo;
import compilador.nativo.ResultadoCompilacaoNativa;
import compilador.parser.Parser;
import compilador.semantico.AnalisadorSemantico;

public class IDE extends JFrame {

    private static final Color COR_INFO = new Color(86, 156, 214);
    private static final Color COR_SUCESSO = new Color(106, 192, 106);
    private static final Color COR_ERRO = new Color(224, 90, 90);
    private static final Color COR_AVISO = new Color(220, 165, 70);

    private static final Color ESCURO_FUNDO_PRINCIPAL = new Color(43, 43, 43);
    private static final Color ESCURO_FUNDO_EDITOR = new Color(30, 30, 30);
    private static final Color ESCURO_TEXTO = Color.WHITE;
    private static final Color ESCURO_BOTAO = new Color(60, 63, 65);

    private static final Color CLARO_FUNDO_PRINCIPAL = new Color(240, 240, 240);
    private static final Color CLARO_FUNDO_EDITOR = Color.WHITE;
    private static final Color CLARO_TEXTO = Color.BLACK;
    private static final Color CLARO_BOTAO = new Color(220, 220, 220);

    private static final Color COR_SELECAO = new Color(75, 110, 175);

    private static final int TECLA_ATALHO = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

    private static final String CODIGO_EXEMPLO =
            "inteiro x = 10;\n" +
            "inteiro y = 3;\n" +
            "real resultado = 0.0;\n" +
            "\n" +
            "enquanto (x > 0) {\n" +
            "    resultado = x // y;\n" +
            "    se (resultado > 1.0) {\n" +
            "        escreva(resultado);\n" +
            "    } senao {\n" +
            "        escreva(x);\n" +
            "    }\n" +
            "    x = x - 1;\n" +
            "}\n" +
            "escreva(resultado);\n";

    private boolean isDarkMode = true;

    private final List<JButton> botoes = new ArrayList<>();
    private final List<JScrollPane> scrolls = new ArrayList<>();

    private final JTextArea areaCodigoFonte = criarAreaTexto(true);
    private final JTextArea areaTokens = criarAreaTexto(false);
    private final JTextArea areaAst = criarAreaTexto(false);
    private final JTextArea areaTabelaSimbolos = criarAreaTexto(false);
    private final JTextArea areaCodigoC = criarAreaTexto(false);
    private final JTextPane areaConsole = new JTextPane();
    private final JButton botaoCompilarRodar = new JButton("▶️ Compilar e Rodar");

    private Path arquivoAtual;

    private JPanel painelFerramentas;
    private JTabbedPane abas;
    private JSplitPane splitSuperior;
    private JSplitPane splitPrincipal;

    public IDE() {
        super("IDE - Compilador RPM");
        montarInterface();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new IDE().setVisible(true));
    }

    private void montarInterface() {
        aplicarTemaUIManager();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        areaCodigoFonte.setText(CODIGO_EXEMPLO);
        areaConsole.setEditable(false);
        areaConsole.setFont(escolherFonteMonoespacada());

        abas = new JTabbedPane();
        abas.addTab("📝 Tokens", criarScrollTema(areaTokens));
        abas.addTab("🌳 AST", criarScrollTema(areaAst));
        abas.addTab("📊 Tabela", criarScrollTema(areaTabelaSimbolos));
        abas.addTab("⚙️ C Gerado", criarScrollTema(areaCodigoC));
        abas.setOpaque(true);

        splitSuperior = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, criarScrollTema(areaCodigoFonte), abas);
        splitSuperior.setResizeWeight(0.5);

        JScrollPane scrollConsole = criarScrollTema(areaConsole);
        scrollConsole.setPreferredSize(new Dimension(100, 180));

        splitPrincipal = new JSplitPane(JSplitPane.VERTICAL_SPLIT, splitSuperior, scrollConsole);
        splitPrincipal.setResizeWeight(0.75);

        atualizarTitulo();
        registrarAtalhos();

        painelFerramentas = criarPainelFerramentas();

        JComponent raizConteudo = (JComponent) getContentPane();
        raizConteudo.setLayout(new BorderLayout());
        raizConteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raizConteudo.add(painelFerramentas, BorderLayout.NORTH);
        raizConteudo.add(splitPrincipal, BorderLayout.CENTER);

        aplicarTema();
    }

    private Color corFundoPrincipal() {
        return isDarkMode ? ESCURO_FUNDO_PRINCIPAL : CLARO_FUNDO_PRINCIPAL;
    }

    private Color corFundoEditor() {
        return isDarkMode ? ESCURO_FUNDO_EDITOR : CLARO_FUNDO_EDITOR;
    }

    private Color corTexto() {
        return isDarkMode ? ESCURO_TEXTO : CLARO_TEXTO;
    }

    private Color corBotao() {
        return isDarkMode ? ESCURO_BOTAO : CLARO_BOTAO;
    }

    private void alternarTema() {
        isDarkMode = !isDarkMode;
        aplicarTema();
    }

    private void aplicarTema() {
        aplicarTemaUIManager();
        aplicarTemaAbasUIManager();

        SwingUtilities.updateComponentTreeUI(this);

        Color fundoPrincipal = corFundoPrincipal();
        Color texto = corTexto();

        getContentPane().setBackground(fundoPrincipal);
        painelFerramentas.setBackground(fundoPrincipal);
        splitSuperior.setBackground(fundoPrincipal);
        splitPrincipal.setBackground(fundoPrincipal);
        abas.setBackground(fundoPrincipal);
        abas.setForeground(texto);

        aplicarTemaTexto(areaCodigoFonte);
        aplicarTemaTexto(areaTokens);
        aplicarTemaTexto(areaAst);
        aplicarTemaTexto(areaTabelaSimbolos);
        aplicarTemaTexto(areaCodigoC);
        aplicarTemaTexto(areaConsole);

        for (JScrollPane scroll : scrolls) {
            aplicarTemaScroll(scroll);
        }
        for (JButton botao : botoes) {
            aplicarTemaBotao(botao);
        }

        revalidate();
        repaint();
    }

    private void aplicarTemaUIManager() {
        Color fundo = corFundoPrincipal();
        Color texto = corTexto();
        UIManager.put("OptionPane.background", fundo);
        UIManager.put("OptionPane.messageForeground", texto);
        UIManager.put("Panel.background", fundo);
    }

    private void aplicarTemaAbasUIManager() {
        if (isDarkMode) {
            UIManager.put("TabbedPane.selected", new Color(70, 73, 75));
            UIManager.put("TabbedPane.contentAreaColor", new Color(30, 30, 30));
        } else {
            UIManager.put("TabbedPane.selected", Color.WHITE);
            UIManager.put("TabbedPane.contentAreaColor", Color.LIGHT_GRAY);
        }
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.foreground", corTexto());
    }

    private void aplicarTemaTexto(JTextComponent componente) {
        componente.setBackground(corFundoEditor());
        componente.setForeground(corTexto());
        componente.setCaretColor(corTexto());
        componente.setSelectionColor(COR_SELECAO);
    }

    private JScrollPane criarScrollTema(Component visualizacao) {
        JScrollPane scroll = new JScrollPane(visualizacao);
        scroll.setBorder(null);
        scrolls.add(scroll);
        aplicarTemaScroll(scroll);
        return scroll;
    }

    private void aplicarTemaScroll(JScrollPane scroll) {
        scroll.setBackground(corFundoEditor());
        scroll.getViewport().setBackground(corFundoEditor());
    }

    private void estilizarBotao(JButton botao) {
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);
        botao.setFocusPainted(false);
        botao.setMargin(new Insets(8, 14, 8, 14));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botoes.add(botao);
        aplicarTemaBotao(botao);
    }

    private void aplicarTemaBotao(JButton botao) {
        botao.setBackground(corBotao());
        botao.setForeground(corTexto());
    }

    private void registrarAtalhos() {
        var inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var actionMap = getRootPane().getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, TECLA_ATALHO), "salvarViaAtalho");
        actionMap.put("salvarViaAtalho", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarArquivo();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_O, TECLA_ATALHO), "abrirViaAtalho");
        actionMap.put("abrirViaAtalho", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirArquivo();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "compilarViaAtalho");
        actionMap.put("compilarViaAtalho", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                compilarERodar();
            }
        });
    }

    private JFileChooser criarSeletorArquivo() {
        JFileChooser seletor = new JFileChooser();
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos Compilador RPM (*.mz)", "mz"));
        seletor.setAcceptAllFileFilterUsed(false);
        return seletor;
    }

    private void abrirArquivo() {
        JFileChooser seletor = criarSeletorArquivo();
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path arquivo = seletor.getSelectedFile().toPath();
        try {
            areaCodigoFonte.setText(Files.readString(arquivo));
            arquivoAtual = arquivo;
            atualizarTitulo();
            consoleAppend("Arquivo aberto: " + arquivo, COR_INFO);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível abrir o arquivo: " + e.getMessage(),
                    "Erro ao abrir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean salvarArquivo() {
        if (arquivoAtual == null) {
            return salvarArquivoComo();
        }
        return gravarArquivo(arquivoAtual);
    }

    private boolean salvarArquivoComo() {
        JFileChooser seletor = criarSeletorArquivo();
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        Path arquivo = seletor.getSelectedFile().toPath();
        if (!arquivo.toString().endsWith(".mz")) {
            arquivo = arquivo.resolveSibling(arquivo.getFileName() + ".mz");
        }
        if (!gravarArquivo(arquivo)) {
            return false;
        }
        arquivoAtual = arquivo;
        atualizarTitulo();
        return true;
    }

    private boolean gravarArquivo(Path arquivo) {
        try {
            Files.writeString(arquivo, areaCodigoFonte.getText());
            consoleAppend("Arquivo salvo: " + arquivo, COR_SUCESSO);
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar o arquivo: " + e.getMessage(),
                    "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void atualizarTitulo() {
        String nomeArquivo = arquivoAtual != null ? arquivoAtual.getFileName().toString() : "(novo)";
        setTitle("IDE - Compilador RPM - " + nomeArquivo);
    }

    private JPanel criarPainelFerramentas() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton botaoAbrir = new JButton("📂 Abrir");
        botaoAbrir.addActionListener(e -> abrirArquivo());
        estilizarBotao(botaoAbrir);
        painel.add(botaoAbrir);

        JButton botaoSalvar = new JButton("💾 Salvar");
        botaoSalvar.addActionListener(e -> salvarArquivo());
        estilizarBotao(botaoSalvar);
        painel.add(botaoSalvar);

        JButton botaoSalvarComo = new JButton("📝 Salvar Como");
        botaoSalvarComo.addActionListener(e -> salvarArquivoComo());
        estilizarBotao(botaoSalvarComo);
        painel.add(botaoSalvarComo);

        botaoCompilarRodar.addActionListener(e -> compilarERodar());
        estilizarBotao(botaoCompilarRodar);
        painel.add(botaoCompilarRodar);

        JButton botaoLimpar = new JButton("🗑 Limpar");
        botaoLimpar.addActionListener(e -> limparTudo());
        estilizarBotao(botaoLimpar);
        painel.add(botaoLimpar);

        JButton botaoAlternarTema = new JButton("🌓 Alternar Tema");
        botaoAlternarTema.addActionListener(e -> alternarTema());
        estilizarBotao(botaoAlternarTema);
        painel.add(botaoAlternarTema);

        return painel;
    }

    private void limparTudo() {
        areaCodigoFonte.setText("");
        areaTokens.setText("");
        areaAst.setText("");
        areaTabelaSimbolos.setText("");
        areaCodigoC.setText("");
        areaConsole.setText("");
        arquivoAtual = null;
        atualizarTitulo();
    }

    private void compilarERodar() {
        if (arquivoAtual == null) {
            int opcao = JOptionPane.showConfirmDialog(this,
                    "O arquivo ainda não foi salvo. Deseja salvar agora antes de compilar?",
                    "Arquivo não salvo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (opcao != JOptionPane.YES_OPTION || !salvarArquivoComo()) {
                return;
            }
        } else if (!salvarArquivo()) {
            return;
        }

        botaoCompilarRodar.setEnabled(false);
        areaTokens.setText("");
        areaAst.setText("");
        areaTabelaSimbolos.setText("");
        areaCodigoC.setText("");
        areaConsole.setText("");
        consoleAppend("--- Compilando ---", COR_INFO);

        String codigoFonte = areaCodigoFonte.getText();
        Path arquivoFonte = arquivoAtual;
        new Thread(() -> {
            try {
                executarPipelineCompleto(codigoFonte, arquivoFonte);
            } finally {
                SwingUtilities.invokeLater(() -> botaoCompilarRodar.setEnabled(true));
            }
        }, "ide-compilacao").start();
    }

    private void executarPipelineCompleto(String codigoFonte, Path arquivoFonte) {
        try {
            Lexer lexer = new Lexer(codigoFonte);
            List<Token> tokens = lexer.tokenizar();
            atualizarAba(areaTokens, formatarTokens(tokens));

            Parser parser = new Parser(tokens);
            NoPrograma programa = parser.parsePrograma();
            atualizarAba(areaAst, programa.paraTexto());

            AnalisadorSemantico analisador = new AnalisadorSemantico();
            analisador.analisar(programa);
            atualizarAba(areaTabelaSimbolos, analisador.obterTabelaSimbolosFormatada());

            GeradorC gerador = new GeradorC();
            String codigoC = gerador.gerar(programa);
            atualizarAba(areaCodigoC, codigoC);

            Path arquivoC = GeradorC.resolverArquivoSaida(arquivoFonte);
            Files.writeString(arquivoC, codigoC);

            Path executavel = CompiladorNativo.resolverCaminhoExecutavel(arquivoFonte, System.getProperty("os.name"));

            consoleAppend("Código C gerado com sucesso em " + arquivoC + ". Compilando binário nativo...", COR_INFO);
            compilarERodarBinario(arquivoC, executavel);
        } catch (ErroLexico | ErroSintatico | ErroSemantico e) {
            consoleAppend(e.getMessage(), COR_ERRO);
        } catch (IOException e) {
            consoleAppend("Erro de E/S: " + e.getMessage(), COR_ERRO);
        }
    }

    private void compilarERodarBinario(Path arquivoC, Path executavel) {
        ResultadoCompilacaoNativa resultado;
        try {
            resultado = CompiladorNativo.compilar(arquivoC.toString(), executavel.toString());
        } catch (IOException e) {
            consoleAppend(
                    "[Aviso] GCC não encontrado no sistema. O código C foi gerado, mas o binário não pode ser criado.",
                    COR_AVISO);
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            consoleAppend("[Aviso] A compilação via GCC foi interrompida.", COR_AVISO);
            return;
        }

        if (!resultado.sucesso()) {
            consoleAppend(resultado.saidaErro(), COR_ERRO);
            consoleAppend("[Erro Fatal] Falha ao compilar o binário nativo via GCC", COR_ERRO);
            return;
        }

        consoleAppend("[OK] Binário compilado com sucesso. Executando...", COR_SUCESSO);
        executarBinario(executavel);
    }

    private static final int MAX_TENTATIVAS_EXECUCAO = 4;
    private static final long ESPERA_ENTRE_TENTATIVAS_MS = 500;

    private void executarBinario(Path executavel) {
        File arquivoExecutavel = executavel.toAbsolutePath().toFile();
        arquivoExecutavel.setExecutable(true);

        Process processo = iniciarProcessoComRetentativa(arquivoExecutavel);
        if (processo == null) {
            return;
        }

        try {
            processo.getOutputStream().close();

            StringBuilder saida = new StringBuilder();
            Thread leitor = new Thread(() -> {
                try (BufferedReader leitorSaida = new BufferedReader(
                        new InputStreamReader(processo.getInputStream(), StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = leitorSaida.readLine()) != null) {
                        synchronized (saida) {
                            saida.append(linha).append("\n");
                        }
                    }
                } catch (IOException streamEncerrado) {
                    // o stream é fechado ao destruir o processo; nada a fazer aqui.
                }
            }, "ide-leitura-saida");
            leitor.setDaemon(true);
            leitor.start();

            boolean terminou = processo.waitFor(10, TimeUnit.SECONDS);
            if (!terminou) {
                processo.destroyForcibly();
                consoleAppend(
                        "[Aviso] O programa não terminou em 10s e foi interrompido (possível loop infinito).",
                        COR_AVISO);
            }
            leitor.join(2000);

            String textoSaida;
            synchronized (saida) {
                textoSaida = saida.toString();
            }
            if (!textoSaida.isBlank()) {
                consoleAppend("--- Saída do programa ---\n" + textoSaida.stripTrailing(), corTexto());
            }
            if (terminou) {
                consoleAppend("[OK] Execução finalizada (código de saída: " + processo.exitValue() + ")",
                        COR_SUCESSO);
            }
        } catch (IOException e) {
            consoleAppend("[Erro] Não foi possível executar o binário gerado: " + e.getMessage(), COR_ERRO);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Process iniciarProcessoComRetentativa(File arquivoExecutavel) {
        for (int tentativa = 1; tentativa <= MAX_TENTATIVAS_EXECUCAO; tentativa++) {
            try {
                ProcessBuilder processBuilder = new ProcessBuilder(arquivoExecutavel.getAbsolutePath());
                processBuilder.redirectErrorStream(true);
                return processBuilder.start();
            } catch (IOException e) {
                boolean ultimaTentativa = tentativa == MAX_TENTATIVAS_EXECUCAO;
                if (!ehAcessoNegado(e) || ultimaTentativa) {
                    if (ultimaTentativa && ehAcessoNegado(e)) {
                        consoleAppend(
                                "[Erro] Acesso negado ao executar o binário. O arquivo pode estar sendo verificado "
                                        + "pelo antivírus. Tente rodar manualmente a partir da pasta /out.",
                                COR_ERRO);
                    } else {
                        consoleAppend("[Erro] Não foi possível executar o binário gerado: " + e.getMessage(),
                                COR_ERRO);
                    }
                    return null;
                }
                try {
                    Thread.sleep(ESPERA_ENTRE_TENTATIVAS_MS);
                } catch (InterruptedException interrompida) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }

    private static boolean ehAcessoNegado(IOException e) {
        String mensagem = e.getMessage();
        return mensagem != null && mensagem.contains("error=5") && mensagem.contains("Acesso negado");
    }

    private void atualizarAba(JTextArea area, String texto) {
        SwingUtilities.invokeLater(() -> area.setText(texto));
    }

    private void consoleAppend(String texto, Color cor) {
        SwingUtilities.invokeLater(() -> {
            StyledDocument documento = areaConsole.getStyledDocument();
            Style estilo = areaConsole.addStyle(null, null);
            StyleConstants.setForeground(estilo, cor);
            try {
                documento.insertString(documento.getLength(), texto + "\n", estilo);
            } catch (BadLocationException posicaoInvalida) {
                // não deveria ocorrer, pois sempre inserimos no final do documento.
            }
            areaConsole.setCaretPosition(documento.getLength());
        });
    }

    private static String formatarTokens(List<Token> tokens) {
        StringBuilder sb = new StringBuilder();
        for (Token token : tokens) {
            sb.append(token).append("\n");
        }
        return sb.toString();
    }

    private JTextArea criarAreaTexto(boolean editavel) {
        JTextArea area = new JTextArea();
        area.setEditable(editavel);
        area.setFont(escolherFonteMonoespacada());
        area.setTabSize(4);
        aplicarTemaTexto(area);
        return area;
    }

    private static Font escolherFonteMonoespacada() {
        List<String> disponiveis = List.of(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String preferida : List.of("Consolas", "Courier New")) {
            if (disponiveis.contains(preferida)) {
                return new Font(preferida, Font.PLAIN, 14);
            }
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, 14);
    }
}
