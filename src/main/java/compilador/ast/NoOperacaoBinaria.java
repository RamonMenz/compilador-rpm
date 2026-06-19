package compilador.ast;

import compilador.lexer.TokenType;

public class NoOperacaoBinaria implements Expressao {
    private final TokenType operador;
    private final String simbolo;
    private final Expressao esquerda;
    private final Expressao direita;
    private final int linha;
    private final int coluna;

    public NoOperacaoBinaria(TokenType operador, String simbolo, Expressao esquerda, Expressao direita,
            int linha, int coluna) {
        this.operador = operador;
        this.simbolo = simbolo;
        this.esquerda = esquerda;
        this.direita = direita;
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public TokenType getOperador() {
        return operador;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public Expressao getEsquerda() {
        return esquerda;
    }

    public Expressao getDireita() {
        return direita;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "OperacaoBinaria(" + simbolo + ")", destino);
        esquerda.imprimir(nivel + 1, destino);
        direita.imprimir(nivel + 1, destino);
    }
}
