package compilador.ast;

import java.util.List;

public class NoPrograma implements NoAST {
    private final List<Comando> comandos;

    public NoPrograma(List<Comando> comandos) {
        this.comandos = comandos;
    }

    public List<Comando> getComandos() {
        return comandos;
    }

    @Override
    public void imprimir(int nivel, StringBuilder destino) {
        imprimirLinha(nivel, "Programa", destino);
        for (Comando comando : comandos) {
            comando.imprimir(nivel + 1, destino);
        }
    }
}
