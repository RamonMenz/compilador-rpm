package compilador.ast;

public class NoSe implements Comando {
    private final Expressao condicao;
    private final NoBloco blocoSe;
    private final NoBloco blocoSenao;
    private final int linha;
    private final int coluna;

    public NoSe(Expressao condicao, NoBloco blocoSe, NoBloco blocoSenao, int linha, int coluna) {
        this.condicao = condicao;
        this.blocoSe = blocoSe;
        this.blocoSenao = blocoSenao;
        this.linha = linha;
        this.coluna = coluna;
    }

    public Expressao getCondicao() {
        return condicao;
    }

    public NoBloco getBlocoSe() {
        return blocoSe;
    }

    public NoBloco getBlocoSenao() {
        return blocoSenao;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Se", destino);
        condicao.imprimir(nivel + 1, destino);
        blocoSe.imprimir(nivel + 1, destino);
        if (blocoSenao != null) {
            imprimirLinha(nivel, "Senao", destino);
            blocoSenao.imprimir(nivel + 1, destino);
        }
    }
}
