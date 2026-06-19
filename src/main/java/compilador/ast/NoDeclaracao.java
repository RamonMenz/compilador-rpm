package compilador.ast;

import compilador.lexer.TokenType;

public class NoDeclaracao implements Comando {
    private final TokenType tipo;
    private final String id;
    private final Expressao expressao;
    private final int linha;
    private final int coluna;

    public NoDeclaracao(TokenType tipo, String id, Expressao expressao, int linha, int coluna) {
        this.tipo = tipo;
        this.id = id;
        this.expressao = expressao;
        this.linha = linha;
        this.coluna = coluna;
    }

    public TokenType getTipo() {
        return tipo;
    }

    public String getId() {
        return id;
    }

    public Expressao getExpressao() {
        return expressao;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Declaracao(" + tipo + " " + id + ")", destino);
        expressao.imprimir(nivel + 1, destino);
    }
}
