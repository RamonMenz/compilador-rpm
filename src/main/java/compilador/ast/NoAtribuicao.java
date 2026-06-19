package compilador.ast;

public class NoAtribuicao implements Comando {
    private final String id;
    private final Expressao expressao;
    private final int linha;
    private final int coluna;

    public NoAtribuicao(String id, Expressao expressao, int linha, int coluna) {
        this.id = id;
        this.expressao = expressao;
        this.linha = linha;
        this.coluna = coluna;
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
        imprimirLinha(nivel, "Atribuicao(" + id + ")", destino);
        expressao.imprimir(nivel + 1, destino);
    }
}
