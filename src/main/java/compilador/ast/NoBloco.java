package compilador.ast;

import java.util.List;

public class NoBloco implements NoAST {
    private final List<Comando> comandos;

    public NoBloco(List<Comando> comandos) {
        this.comandos = comandos;
    }

    public List<Comando> getComandos() {
        return comandos;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Bloco", destino);
        for (Comando comando : comandos) {
            comando.imprimir(nivel + 1, destino);
        }
    }
}
