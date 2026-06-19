package compilador.ast;

public class NoEnquanto implements Comando {
    private final Expressao condicao;
    private final NoBloco bloco;
    private final int linha;
    private final int coluna;

    public NoEnquanto(Expressao condicao, NoBloco bloco, int linha, int coluna) {
        this.condicao = condicao;
        this.bloco = bloco;
        this.linha = linha;
        this.coluna = coluna;
    }

    public Expressao getCondicao() {
        return condicao;
    }

    public NoBloco getBloco() {
        return bloco;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Enquanto", destino);
        condicao.imprimir(nivel + 1, destino);
        bloco.imprimir(nivel + 1, destino);
    }
}
