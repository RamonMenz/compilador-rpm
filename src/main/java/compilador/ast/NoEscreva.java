package compilador.ast;

public class NoEscreva implements Comando {
    private final Expressao expressao;
    private final int linha;
    private final int coluna;

    public NoEscreva(Expressao expressao, int linha, int coluna) {
        this.expressao = expressao;
        this.linha = linha;
        this.coluna = coluna;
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
        imprimirLinha(nivel, "Escreva", destino);
        expressao.imprimir(nivel + 1, destino);
    }
}
