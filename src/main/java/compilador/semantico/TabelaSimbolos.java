package compilador.semantico;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import compilador.erros.ErroSemantico;
import compilador.lexer.TokenType;

public class TabelaSimbolos {
    private final Deque<Map<String, TokenType>> escopos = new ArrayDeque<>();

    public TabelaSimbolos() {
        entrarEscopo();
    }

    public void entrarEscopo() {
        escopos.push(new HashMap<>());
    }

    public void sairEscopo() {
        escopos.pop();
    }

    public void declarar(String nome, TokenType tipo, int linha, int coluna) {
        Map<String, TokenType> escopoAtual = escopos.peek();
        if (escopoAtual.containsKey(nome)) {
            throw new ErroSemantico(
                    "Variável '" + nome + "' já foi declarada neste escopo", linha, coluna);
        }
        escopoAtual.put(nome, tipo);
    }

    public TokenType buscar(String nome, int linha, int coluna) {
        for (Map<String, TokenType> escopo : escopos) {
            if (escopo.containsKey(nome)) {
                return escopo.get(nome);
            }
        }
        throw new ErroSemantico("Variável '" + nome + "' não foi declarada", linha, coluna);
    }
}
