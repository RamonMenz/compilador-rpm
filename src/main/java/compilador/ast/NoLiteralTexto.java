package compilador.ast;

public class NoLiteralTexto implements Expressao {
    private final String valor;

    public NoLiteralTexto(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "LiteralTexto(\"" + valor + "\")", destino);
    }
}
