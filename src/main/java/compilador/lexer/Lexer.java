package compilador.lexer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import compilador.erros.ErroLexico;

public class Lexer {
    private final String fonte;
    private int pos = 0;
    private int linha = 1;
    private int coluna = 1;

    private static final Map<String, TokenType> PALAVRAS_RESERVADAS = new HashMap<>();
    static {
        PALAVRAS_RESERVADAS.put("inteiro", TokenType.INTEIRO);
        PALAVRAS_RESERVADAS.put("real", TokenType.REAL);
        PALAVRAS_RESERVADAS.put("texto", TokenType.TEXTO);
        PALAVRAS_RESERVADAS.put("logico", TokenType.LOGICO);
        PALAVRAS_RESERVADAS.put("se", TokenType.SE);
        PALAVRAS_RESERVADAS.put("senao", TokenType.SENAO);
        PALAVRAS_RESERVADAS.put("enquanto", TokenType.ENQUANTO);
        PALAVRAS_RESERVADAS.put("para", TokenType.PARA);
        PALAVRAS_RESERVADAS.put("leia", TokenType.LEIA);
        PALAVRAS_RESERVADAS.put("escreva", TokenType.ESCREVA);
        PALAVRAS_RESERVADAS.put("verdadeiro", TokenType.VERDADEIRO);
        PALAVRAS_RESERVADAS.put("falso", TokenType.FALSO);
    }

    public Lexer(String fonte) {
        this.fonte = fonte;
    }

    public List<Token> tokenizar() {
        List<Token> tokens = new ArrayList<>();
        Token token = proximoToken();
        while (token.getTipo() != TokenType.EOF) {
            tokens.add(token);
            token = proximoToken();
        }
        tokens.add(token);
        return tokens;
    }

    private Token proximoToken() {
        ignorarEspacosEBrancos();

        if (fimDeArquivo()) {
            return new Token(TokenType.EOF, "", linha, coluna);
        }

        int linhaInicio = linha;
        int colunaInicio = coluna;
        char c = atual();

        if (Character.isLetter(c)) {
            return lerIdentificadorOuPalavraReservada(linhaInicio, colunaInicio);
        }

        if (Character.isDigit(c)) {
            return lerNumero(linhaInicio, colunaInicio);
        }

        if (c == '"') {
            return lerTextoLiteral(linhaInicio, colunaInicio);
        }

        return lerOperadorOuDelimitador(linhaInicio, colunaInicio);
    }

    private Token lerIdentificadorOuPalavraReservada(int linhaInicio, int colunaInicio) {
        StringBuilder sb = new StringBuilder();
        while (!fimDeArquivo() && (Character.isLetterOrDigit(atual()) || atual() == '_')) {
            sb.append(avancar());
        }
        String lexema = sb.toString();
        TokenType tipo = PALAVRAS_RESERVADAS.getOrDefault(lexema, TokenType.ID);
        return new Token(tipo, lexema, linhaInicio, colunaInicio);
    }

    private Token lerNumero(int linhaInicio, int colunaInicio) {
        StringBuilder sb = new StringBuilder();
        while (!fimDeArquivo() && Character.isDigit(atual())) {
            sb.append(avancar());
        }

        if (!fimDeArquivo() && atual() == '.' && proximo() != '\0' && Character.isDigit(proximo())) {
            sb.append(avancar());
            while (!fimDeArquivo() && Character.isDigit(atual())) {
                sb.append(avancar());
            }
            return new Token(TokenType.NUM_REAL, sb.toString(), linhaInicio, colunaInicio);
        }

        return new Token(TokenType.NUM_INT, sb.toString(), linhaInicio, colunaInicio);
    }

    private Token lerTextoLiteral(int linhaInicio, int colunaInicio) {
        avancar(); // consome a aspa inicial
        StringBuilder sb = new StringBuilder();
        while (!fimDeArquivo() && atual() != '"') {
            if (atual() == '\n') {
                throw new ErroLexico("Texto literal não terminado antes do fim da linha", linhaInicio, colunaInicio);
            }
            sb.append(avancar());
        }
        if (fimDeArquivo()) {
            throw new ErroLexico("Texto literal não terminado", linhaInicio, colunaInicio);
        }
        avancar(); // consome a aspa final
        return new Token(TokenType.TEXTO_LITERAL, sb.toString(), linhaInicio, colunaInicio);
    }

    private Token lerOperadorOuDelimitador(int linhaInicio, int colunaInicio) {
        char c = avancar();
        switch (c) {
            case '+': return new Token(TokenType.MAIS, "+", linhaInicio, colunaInicio);
            case '-': return new Token(TokenType.MENOS, "-", linhaInicio, colunaInicio);
            case '*': return new Token(TokenType.MULT, "*", linhaInicio, colunaInicio);
            case '%': return new Token(TokenType.MOD, "%", linhaInicio, colunaInicio);
            case '^': return new Token(TokenType.POT, "^", linhaInicio, colunaInicio);
            case '(': return new Token(TokenType.ABRE_PAREN, "(", linhaInicio, colunaInicio);
            case ')': return new Token(TokenType.FECHA_PAREN, ")", linhaInicio, colunaInicio);
            case '{': return new Token(TokenType.ABRE_CHAVE, "{", linhaInicio, colunaInicio);
            case '}': return new Token(TokenType.FECHA_CHAVE, "}", linhaInicio, colunaInicio);
            case ';': return new Token(TokenType.PONTO_VIRGULA, ";", linhaInicio, colunaInicio);
            case '/':
                if (!fimDeArquivo() && atual() == '/') {
                    avancar();
                    return new Token(TokenType.DIV_INTEIRA, "//", linhaInicio, colunaInicio);
                }
                return new Token(TokenType.DIV, "/", linhaInicio, colunaInicio);
            case '=':
                if (!fimDeArquivo() && atual() == '=') {
                    avancar();
                    return new Token(TokenType.IGUAL_IGUAL, "==", linhaInicio, colunaInicio);
                }
                return new Token(TokenType.IGUAL, "=", linhaInicio, colunaInicio);
            case '!':
                if (!fimDeArquivo() && atual() == '=') {
                    avancar();
                    return new Token(TokenType.DIFERENTE, "!=", linhaInicio, colunaInicio);
                }
                throw new ErroLexico("Caractere inesperado '!'", linhaInicio, colunaInicio);
            case '>':
                if (!fimDeArquivo() && atual() == '=') {
                    avancar();
                    return new Token(TokenType.MAIOR_IGUAL, ">=", linhaInicio, colunaInicio);
                }
                return new Token(TokenType.MAIOR, ">", linhaInicio, colunaInicio);
            case '<':
                if (!fimDeArquivo() && atual() == '=') {
                    avancar();
                    return new Token(TokenType.MENOR_IGUAL, "<=", linhaInicio, colunaInicio);
                }
                return new Token(TokenType.MENOR, "<", linhaInicio, colunaInicio);
            default:
                throw new ErroLexico("Caractere inesperado '" + c + "'", linhaInicio, colunaInicio);
        }
    }

    private void ignorarEspacosEBrancos() {
        while (!fimDeArquivo()) {
            char c = atual();
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                avancar();
            } else {
                break;
            }
        }
    }

    private boolean fimDeArquivo() {
        return pos >= fonte.length();
    }

    private char atual() {
        return fonte.charAt(pos);
    }

    private char proximo() {
        if (pos + 1 >= fonte.length()) {
            return '\0';
        }
        return fonte.charAt(pos + 1);
    }

    private char avancar() {
        char c = fonte.charAt(pos);
        pos++;
        if (c == '\n') {
            linha++;
            coluna = 1;
        } else {
            coluna++;
        }
        return c;
    }
}
