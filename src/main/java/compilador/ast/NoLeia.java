package compilador.ast;

public class NoLeia implements Comando {
    private final String id;
    private final int linha;
    private final int coluna;

    public NoLeia(String id, int linha, int coluna) {
        this.id = id;
        this.linha = linha;
        this.coluna = coluna;
    }

    public String getId() {
        return id;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Leia(" + id + ")", destino);
    }
}
