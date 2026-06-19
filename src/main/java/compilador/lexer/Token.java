package compilador.lexer;

public class Token {
    private final TokenType tipo;
    private final String valor;
    private final int linha;
    private final int coluna;

    public Token(TokenType tipo, String valor, int linha, int coluna) {
        this.tipo = tipo;
        this.valor = valor;
        this.linha = linha;
        this.coluna = coluna;
    }

    public TokenType getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    @Override
    public String toString() {
        return String.format("Token[%s, '%s', linha=%d, coluna=%d]", tipo, valor, linha, coluna);
    }
}
