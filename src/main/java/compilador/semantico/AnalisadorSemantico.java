package compilador.semantico;

import java.util.ArrayList;
import java.util.List;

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
import compilador.erros.ErroSemantico;
import compilador.lexer.TokenType;

public class AnalisadorSemantico {
    private final TabelaSimbolos tabela = new TabelaSimbolos();
    private final List<String> registroSimbolos = new ArrayList<>();
    private int profundidadeEscopo = 0;

    public void analisar(NoPrograma programa) {
        for (Comando comando : programa.getComandos()) {
            analisarComando(comando);
        }
    }

    public String obterTabelaSimbolosFormatada() {
        if (registroSimbolos.isEmpty()) {
            return "(nenhuma variável declarada)";
        }
        return String.join("\n", registroSimbolos);
    }

    private void analisarComando(Comando comando) {
        if (comando instanceof NoDeclaracao) {
            analisarDeclaracao((NoDeclaracao) comando);
        } else if (comando instanceof NoAtribuicao) {
            analisarAtribuicao((NoAtribuicao) comando);
        } else if (comando instanceof NoSe) {
            analisarSe((NoSe) comando);
        } else if (comando instanceof NoEnquanto) {
            analisarEnquanto((NoEnquanto) comando);
        } else if (comando instanceof NoPara) {
            analisarPara((NoPara) comando);
        } else if (comando instanceof NoLeia) {
            analisarLeia((NoLeia) comando);
        } else if (comando instanceof NoEscreva) {
            analisarEscreva((NoEscreva) comando);
        } else {
            throw new IllegalStateException("Comando não suportado pela análise semântica: " + comando.getClass());
        }
    }

    private void analisarDeclaracao(NoDeclaracao no) {
        TokenType tipoExpressao = inferirTipo(no.getExpressao());
        verificarCompatibilidade(no.getTipo(), tipoExpressao, no.getId(), no.getLinha(), no.getColuna());
        tabela.declarar(no.getId(), no.getTipo(), no.getLinha(), no.getColuna());
        registroSimbolos.add(
                "  ".repeat(profundidadeEscopo) + no.getId() + " : " + no.getTipo()
                        + " (linha " + no.getLinha() + ")");
    }

    private void analisarAtribuicao(NoAtribuicao no) {
        TokenType tipoVariavel = tabela.buscar(no.getId(), no.getLinha(), no.getColuna());
        TokenType tipoExpressao = inferirTipo(no.getExpressao());
        verificarCompatibilidade(tipoVariavel, tipoExpressao, no.getId(), no.getLinha(), no.getColuna());
    }

    private void analisarSe(NoSe no) {
        verificarCondicaoLogica(no.getCondicao(), no.getLinha(), no.getColuna());
        analisarBloco(no.getBlocoSe());
        if (no.getBlocoSenao() != null) {
            analisarBloco(no.getBlocoSenao());
        }
    }

    private void analisarEnquanto(NoEnquanto no) {
        verificarCondicaoLogica(no.getCondicao(), no.getLinha(), no.getColuna());
        analisarBloco(no.getBloco());
    }

    private void analisarPara(NoPara no) {
        tabela.entrarEscopo();
        profundidadeEscopo++;
        analisarComando(no.getInicializacao());
        verificarCondicaoLogica(no.getCondicao(), no.getLinha(), no.getColuna());
        analisarAtribuicao(no.getAtribuicao());
        analisarBloco(no.getBloco());
        profundidadeEscopo--;
        tabela.sairEscopo();
    }

    private void analisarLeia(NoLeia no) {
        tabela.buscar(no.getId(), no.getLinha(), no.getColuna());
    }

    private void analisarEscreva(NoEscreva no) {
        inferirTipo(no.getExpressao());
    }

    private void analisarBloco(NoBloco bloco) {
        tabela.entrarEscopo();
        profundidadeEscopo++;
        for (Comando comando : bloco.getComandos()) {
            analisarComando(comando);
        }
        profundidadeEscopo--;
        tabela.sairEscopo();
    }

    private void verificarCondicaoLogica(Expressao condicao, int linha, int coluna) {
        TokenType tipo = inferirTipo(condicao);
        if (tipo != TokenType.LOGICO) {
            throw new ErroSemantico(
                    "A condição deve resultar em 'logico' (use um operador relacional), mas foi encontrado tipo '"
                            + tipo + "'",
                    linha, coluna);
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
            NoIdentificador id = (NoIdentificador) expressao;
            return tabela.buscar(id.getNome(), id.getLinha(), id.getColuna());
        }
        if (expressao instanceof NoOperacaoBinaria) {
            return inferirTipoOperacaoBinaria((NoOperacaoBinaria) expressao);
        }
        throw new IllegalStateException("Expressão não suportada pela análise semântica: " + expressao.getClass());
    }

    private TokenType inferirTipoOperacaoBinaria(NoOperacaoBinaria no) {
        TokenType esquerda = inferirTipo(no.getEsquerda());
        TokenType direita = inferirTipo(no.getDireita());

        if (ehOperadorRelacional(no.getOperador())) {
            if (!tiposCompativeisParaComparacao(esquerda, direita)) {
                throw new ErroSemantico(
                        "Operador '" + no.getSimbolo() + "' não pode comparar tipos '" + esquerda
                                + "' e '" + direita + "'",
                        no.getLinha(), no.getColuna());
            }
            return TokenType.LOGICO;
        }

        if (!ehNumerico(esquerda) || !ehNumerico(direita)) {
            throw new ErroSemantico(
                    "Operador '" + no.getSimbolo() + "' exige operandos numéricos, mas foi encontrado '"
                            + esquerda + "' e '" + direita + "'",
                    no.getLinha(), no.getColuna());
        }
        return (esquerda == TokenType.REAL || direita == TokenType.REAL) ? TokenType.REAL : TokenType.INTEIRO;
    }

    private void verificarCompatibilidade(TokenType esperado, TokenType obtido, String nome, int linha, int coluna) {
        boolean compativel;
        switch (esperado) {
            case INTEIRO:
                compativel = obtido == TokenType.INTEIRO;
                break;
            case REAL:
                compativel = obtido == TokenType.REAL || obtido == TokenType.INTEIRO;
                break;
            case TEXTO:
                compativel = obtido == TokenType.TEXTO;
                break;
            case LOGICO:
                compativel = obtido == TokenType.LOGICO;
                break;
            default:
                compativel = false;
        }
        if (!compativel) {
            throw new ErroSemantico(
                    "Não é possível atribuir um valor do tipo '" + obtido + "' à variável '" + nome
                            + "' do tipo '" + esperado + "'",
                    linha, coluna);
        }
    }

    private boolean ehNumerico(TokenType tipo) {
        return tipo == TokenType.INTEIRO || tipo == TokenType.REAL;
    }

    private boolean tiposCompativeisParaComparacao(TokenType esquerda, TokenType direita) {
        if (ehNumerico(esquerda) && ehNumerico(direita)) {
            return true;
        }
        return esquerda == direita;
    }

    private boolean ehOperadorRelacional(TokenType tipo) {
        return tipo == TokenType.IGUAL_IGUAL || tipo == TokenType.DIFERENTE
                || tipo == TokenType.MAIOR || tipo == TokenType.MENOR
                || tipo == TokenType.MAIOR_IGUAL || tipo == TokenType.MENOR_IGUAL;
    }
}
