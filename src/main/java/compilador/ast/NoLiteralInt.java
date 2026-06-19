package compilador.ast;

public class NoLiteralInt implements Expressao {
    private final int valor;

    public NoLiteralInt(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "LiteralInt(" + valor + ")", destino);
    }
}
