package compilador.ast;

public interface NoAST {
    void imprimir(int nivel, StringBuilder destino);

    default void imprimir(int nivel) {
        StringBuilder destino = new StringBuilder();
        imprimir(nivel, destino);
        System.out.print(destino);
    }

    default String paraTexto() {
        StringBuilder destino = new StringBuilder();
        imprimir(0, destino);
        return destino.toString();
    }

    default void imprimirLinha(int nivel, String texto, StringBuilder destino) {
        for (int i = 0; i < nivel; i++) {
            destino.append("  ");
        }
        destino.append(texto).append("\n");
    }
}
