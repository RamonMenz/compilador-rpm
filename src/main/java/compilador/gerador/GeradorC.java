package compilador.gerador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import compilador.ast.Comando;
import compilador.ast.Expressao;
import compilador.ast.NoAtribuicao;
import compilador.ast.NoBloco;
import compilador.ast.NoDeclaracao;
import compilador.ast.NoEnquanto;
import compilador.ast.NoEscreva;
import compilador.ast.NoIdentificador;
import compilador.ast.NoLeia;
import compilador.ast.NoLiteralInt;
import compilador.ast.NoLiteralLogico;
import compilador.ast.NoLiteralReal;
import compilador.ast.NoLiteralTexto;
import compilador.ast.NoOperacaoBinaria;
import compilador.ast.NoPara;
import compilador.ast.NoPrograma;
import compilador.ast.NoSe;
import compilador.lexer.TokenType;

public class GeradorC {
    private static final Path PASTA_SAIDA = Path.of("out");

    private final StringBuilder corpo = new StringBuilder();
    private final Deque<Map<String, TokenType>> escopos = new ArrayDeque<>();
    private boolean usaString = false;

    public static Path resolverArquivoSaida(Path arquivoFonte) throws IOException {
        Files.createDirectories(PASTA_SAIDA);
        return PASTA_SAIDA.resolve(nomeBaseSemExtensao(arquivoFonte) + ".c");
    }

    private static String nomeBaseSemExtensao(Path arquivo) {
        String nome = arquivo.getFileName().toString();
        int indicePonto = nome.lastIndexOf('.');
        return indicePonto > 0 ? nome.substring(0, indicePonto) : nome;
    }

    public String gerar(NoPrograma programa) {
        escopos.push(new HashMap<>());
        for (Comando comando : programa.getComandos()) {
            gerarComando(comando, 1);
        }
        escopos.pop();

        StringBuilder saida = new StringBuilder();
        saida.append("#include <stdio.h>\n");
        saida.append("#include <math.h>\n");
        saida.append("#include <stdbool.h>\n");
        if (usaString) {
            saida.append("#include <string.h>\n");
        }
        saida.append("\n");
        saida.append("int main() {\n");
        saida.append(corpo);
        saida.append("    return 0;\n");
        saida.append("}\n");
        return saida.toString();
    }

    private void gerarComando(Comando comando, int nivel) {
        if (comando instanceof NoDeclaracao) {
            escrever(nivel, gerarDeclaracaoInline((NoDeclaracao) comando) + ";");
        } else if (comando instanceof NoAtribuicao) {
            escrever(nivel, gerarAtribuicaoInline((NoAtribuicao) comando) + ";");
        } else if (comando instanceof NoSe) {
            gerarSe((NoSe) comando, nivel);
        } else if (comando instanceof NoEnquanto) {
            gerarEnquanto((NoEnquanto) comando, nivel);
        } else if (comando instanceof NoPara) {
            gerarPara((NoPara) comando, nivel);
        } else if (comando instanceof NoLeia) {
            gerarLeia((NoLeia) comando, nivel);
        } else if (comando instanceof NoEscreva) {
            gerarEscreva((NoEscreva) comando, nivel);
        } else {
            throw new IllegalStateException("Comando não suportado pelo gerador de código: " + comando.getClass());
        }
    }

    private String gerarDeclaracaoInline(NoDeclaracao no) {
        TokenType tipo = no.getTipo();
        String expressaoC = gerarExpressao(no.getExpressao());
        registrarVariavel(no.getId(), tipo);
        if (tipo == TokenType.TEXTO) {
            return "char " + no.getId() + "[256] = " + expressaoC;
        }
        return mapTipoC(tipo) + " " + no.getId() + " = " + expressaoC;
    }

    private String gerarAtribuicaoInline(NoAtribuicao no) {
        TokenType tipo = buscarTipo(no.getId());
        String expressaoC = gerarExpressao(no.getExpressao());
        if (tipo == TokenType.TEXTO) {
            usaString = true;
            return "strcpy(" + no.getId() + ", " + expressaoC + ")";
        }
        return no.getId() + " = " + expressaoC;
    }

    private void gerarSe(NoSe no, int nivel) {
        escrever(nivel, "if (" + gerarExpressao(no.getCondicao()) + ") {");
        entrarEscopo();
        gerarBloco(no.getBlocoSe(), nivel + 1);
        sairEscopo();
        if (no.getBlocoSenao() != null) {
            escrever(nivel, "} else {");
            entrarEscopo();
            gerarBloco(no.getBlocoSenao(), nivel + 1);
            sairEscopo();
        }
        escrever(nivel, "}");
    }

    private void gerarEnquanto(NoEnquanto no, int nivel) {
        escrever(nivel, "while (" + gerarExpressao(no.getCondicao()) + ") {");
        entrarEscopo();
        gerarBloco(no.getBloco(), nivel + 1);
        sairEscopo();
        escrever(nivel, "}");
    }

    private void gerarPara(NoPara no, int nivel) {
        entrarEscopo();
        String inicializacaoC = no.getInicializacao() instanceof NoDeclaracao
                ? gerarDeclaracaoInline((NoDeclaracao) no.getInicializacao())
                : gerarAtribuicaoInline((NoAtribuicao) no.getInicializacao());
        String condicaoC = gerarExpressao(no.getCondicao());
        String atribuicaoC = gerarAtribuicaoInline(no.getAtribuicao());

        escrever(nivel, "for (" + inicializacaoC + "; " + condicaoC + "; " + atribuicaoC + ") {");
        gerarBloco(no.getBloco(), nivel + 1);
        escrever(nivel, "}");
        sairEscopo();
    }

    private void gerarLeia(NoLeia no, int nivel) {
        TokenType tipo = buscarTipo(no.getId());
        switch (tipo) {
            case INTEIRO:
                escrever(nivel, "scanf(\"%d\", &" + no.getId() + ");");
                break;
            case REAL:
                escrever(nivel, "scanf(\"%f\", &" + no.getId() + ");");
                break;
            case TEXTO:
                escrever(nivel, "scanf(\"%s\", " + no.getId() + ");");
                break;
            case LOGICO:
                escrever(nivel, "scanf(\"%d\", (int*) &" + no.getId() + ");");
                break;
            default:
                throw new IllegalStateException("Tipo não suportado em 'leia': " + tipo);
        }
    }

    private void gerarEscreva(NoEscreva no, int nivel) {
        TokenType tipo = inferirTipo(no.getExpressao());
        String formato;
        switch (tipo) {
            case INTEIRO:
            case LOGICO:
                formato = "%d\\n";
                break;
            case REAL:
                formato = "%f\\n";
                break;
            case TEXTO:
                formato = "%s\\n";
                break;
            default:
                throw new IllegalStateException("Tipo não suportado em 'escreva': " + tipo);
        }
        escrever(nivel, "printf(\"" + formato + "\", " + gerarExpressao(no.getExpressao()) + ");");
    }

    private void gerarBloco(NoBloco bloco, int nivel) {
        for (Comando comando : bloco.getComandos()) {
            gerarComando(comando, nivel);
        }
    }

    private String gerarExpressao(Expressao expressao) {
        if (expressao instanceof NoLiteralInt) {
            return String.valueOf(((NoLiteralInt) expressao).getValor());
        }
        if (expressao instanceof NoLiteralReal) {
            return ((NoLiteralReal) expressao).getValor() + "f";
        }
        if (expressao instanceof NoLiteralTexto) {
            return "\"" + ((NoLiteralTexto) expressao).getValor() + "\"";
        }
        if (expressao instanceof NoLiteralLogico) {
            return ((NoLiteralLogico) expressao).getValor() ? "true" : "false";
        }
        if (expressao instanceof NoIdentificador) {
            return ((NoIdentificador) expressao).getNome();
        }
        if (expressao instanceof NoOperacaoBinaria) {
            return gerarOperacaoBinaria((NoOperacaoBinaria) expressao);
        }
        throw new IllegalStateException("Expressão não suportada pelo gerador de código: " + expressao.getClass());
    }

    private String gerarOperacaoBinaria(NoOperacaoBinaria no) {
        String esquerdaC = gerarExpressao(no.getEsquerda());
        String direitaC = gerarExpressao(no.getDireita());

        switch (no.getOperador()) {
            case POT:
                return "pow(" + esquerdaC + ", " + direitaC + ")";
            case DIV_INTEIRA:
                return "((int)(" + esquerdaC + ") / (int)(" + direitaC + "))";
            case MOD:
                if (inferirTipo(no.getEsquerda()) == TokenType.REAL || inferirTipo(no.getDireita()) == TokenType.REAL) {
                    return "fmod(" + esquerdaC + ", " + direitaC + ")";
                }
                return "(" + esquerdaC + " % " + direitaC + ")";
            default:
                return "(" + esquerdaC + " " + no.getSimbolo() + " " + direitaC + ")";
        }
    }

    private TokenType inferirTipo(Expressao expressao) {
        if (expressao instanceof NoLiteralInt) {
            return TokenType.INTEIRO;
        }
        if (expressao instanceof NoLiteralReal) {
            return TokenType.REAL;
        }
        if (expressao instanceof NoLiteralTexto) {
            return TokenType.TEXTO;
        }
        if (expressao instanceof NoLiteralLogico) {
            return TokenType.LOGICO;
        }
        if (expressao instanceof NoIdentificador) {
            return buscarTipo(((NoIdentificador) expressao).getNome());
        }
        if (expressao instanceof NoOperacaoBinaria) {
            NoOperacaoBinaria operacao = (NoOperacaoBinaria) expressao;
            if (ehOperadorRelacional(operacao.getOperador())) {
                return TokenType.LOGICO;
            }
            TokenType esquerda = inferirTipo(operacao.getEsquerda());
            TokenType direita = inferirTipo(operacao.getDireita());
            return (esquerda == TokenType.REAL || direita == TokenType.REAL) ? TokenType.REAL : TokenType.INTEIRO;
        }
        throw new IllegalStateException("Expressão não suportada pelo gerador de código: " + expressao.getClass());
    }

    private boolean ehOperadorRelacional(TokenType tipo) {
        return tipo == TokenType.IGUAL_IGUAL || tipo == TokenType.DIFERENTE
                || tipo == TokenType.MAIOR || tipo == TokenType.MENOR
                || tipo == TokenType.MAIOR_IGUAL || tipo == TokenType.MENOR_IGUAL;
    }

    private String mapTipoC(TokenType tipo) {
        switch (tipo) {
            case INTEIRO:
                return "int";
            case REAL:
                return "float";
            case LOGICO:
                return "bool";
            default:
                throw new IllegalStateException("Tipo sem mapeamento direto para C: " + tipo);
        }
    }

    private void registrarVariavel(String nome, TokenType tipo) {
        escopos.peek().put(nome, tipo);
    }

    private TokenType buscarTipo(String nome) {
        for (Map<String, TokenType> escopo : escopos) {
            if (escopo.containsKey(nome)) {
                return escopo.get(nome);
            }
        }
        throw new IllegalStateException("Variável '" + nome + "' não encontrada durante a geração de código");
    }

    private void entrarEscopo() {
        escopos.push(new HashMap<>());
    }

    private void sairEscopo() {
        escopos.pop();
    }

    private void escrever(int nivel, String texto) {
        for (int i = 0; i < nivel; i++) {
            corpo.append("    ");
        }
        corpo.append(texto).append("\n");
    }
}
