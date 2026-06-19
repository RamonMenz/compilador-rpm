package compilador.ast;

public class NoLiteralReal implements Expressao {
    private final double valor;

    public NoLiteralReal(double valor) {
        this.valor = valor;
    }

    public double getValor() {
        return valor;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "LiteralReal(" + valor + ")", destino);
    }
}
