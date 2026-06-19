package compilador.erros;

public class ErroLexico extends RuntimeException {
    private final int linha;
    private final int coluna;

    public ErroLexico(String mensagem, int linha, int coluna) {
        super(String.format("Erro léxico [linha %d, coluna %d]: %s", linha, coluna, mensagem));
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }
}
