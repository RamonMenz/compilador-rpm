package compilador.ast;

public class NoLiteralLogico implements Expressao {
    private final boolean valor;

    public NoLiteralLogico(boolean valor) {
        this.valor = valor;
    }

    public boolean getValor() {
        return valor;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "LiteralLogico(" + valor + ")", destino);
    }
}
