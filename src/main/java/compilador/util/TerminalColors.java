package compilador.util;

public final class TerminalColors {
    private static final String ESC = "";

    public static final String VERMELHO = ESC + "[31m";
    public static final String VERDE = ESC + "[32m";
    public static final String AMARELO = ESC + "[33m";
    public static final String CIANO = ESC + "[36m";
    public static final String RESET = ESC + "[0m";

    private TerminalColors() {
    }
}
