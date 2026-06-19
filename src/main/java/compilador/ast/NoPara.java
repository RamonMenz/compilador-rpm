package compilador.ast;

public class NoPara implements Comando {
    private final Comando inicializacao;
    private final Expressao condicao;
    private final NoAtribuicao atribuicao;
    private final NoBloco bloco;
    private final int linha;
    private final int coluna;

    public NoPara(Comando inicializacao, Expressao condicao, NoAtribuicao atribuicao, NoBloco bloco,
            int linha, int coluna) {
        this.inicializacao = inicializacao;
        this.condicao = condicao;
        this.atribuicao = atribuicao;
        this.bloco = bloco;
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public Comando getInicializacao() {
        return inicializacao;
    }

    public Expressao getCondicao() {
        return condicao;
    }

    public NoAtribuicao getAtribuicao() {
        return atribuicao;
    }

    public NoBloco getBloco() {
        return bloco;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Para", destino);
        inicializacao.imprimir(nivel + 1, destino);
        condicao.imprimir(nivel + 1, destino);
        atribuicao.imprimir(nivel + 1, destino);
        bloco.imprimir(nivel + 1, destino);
    }
}
