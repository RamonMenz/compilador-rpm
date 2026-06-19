package compilador.ast;

public class NoIdentificador implements Expressao {
    private final String nome;
    private final int linha;
    private final int coluna;

    public NoIdentificador(String nome, int linha, int coluna) {
        this.nome = nome;
        this.linha = linha;
        this.coluna = coluna;
    }

    public String getNome() {
        return nome;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Identificador(" + nome + ")", destino);
    }
}
