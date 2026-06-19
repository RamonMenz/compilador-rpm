package compilador.parser;

import java.util.ArrayList;
import java.util.List;

import compilador.ast.Comando;
import compilador.ast.Expressao;
import compilador.ast.NoAtribuicao;
import compilador.ast.NoBloco;
import compilador.ast.NoDeclaracao;
import compilador.ast.NoEnquanto;
import compilador.ast.NoEscreva;
import compilador.ast.NoIdentificador;
import compilador.ast.NoLeia;
import compilador.ast.NoLiteralInt;
import compilador.ast.NoLiteralLogico;
import compilador.ast.NoLiteralReal;
import compilador.ast.NoLiteralTexto;
import compilador.ast.NoOperacaoBinaria;
import compilador.ast.NoPara;
import compilador.ast.NoPrograma;
import compilador.ast.NoSe;
import compilador.erros.ErroSintatico;
import compilador.lexer.Token;
import compilador.lexer.TokenType;

public class Parser {
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public NoPrograma parsePrograma() {
        List<Comando> comandos = new ArrayList<>();
        while (!checar(TokenType.EOF)) {
            comandos.add(parseComando());
        }
        return new NoPrograma(comandos);
    }

    private Comando parseComando() {
        switch (atual().getTipo()) {
            case INTEIRO:
            case REAL:
            case TEXTO:
            case LOGICO:
                return parseDeclaracao(true);
            case ID:
                return parseAtribuicao(true);
            case SE:
                return parseSe();
            case ENQUANTO:
                return parseEnquanto();
            case PARA:
                return parsePara();
            case LEIA:
                return parseLeitura();
            case ESCREVA:
                return parseEscrita();
            default:
                throw erroToken("Comando inesperado");
        }
    }

    private Comando parseDeclaracao(boolean consumirPontoVirgula) {
        Token tipoToken = avancar();
        Token idToken = consumir(TokenType.ID, "Esperado identificador após o tipo");
        consumir(TokenType.IGUAL, "Esperado '=' na declaração");
        Expressao expressao = parseExpressao();
        if (consumirPontoVirgula) {
            consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após a declaração");
        }
        return new NoDeclaracao(tipoToken.getTipo(), idToken.getValor(), expressao,
                tipoToken.getLinha(), tipoToken.getColuna());
    }

    private NoAtribuicao parseAtribuicao(boolean consumirPontoVirgula) {
        Token idToken = consumir(TokenType.ID, "Esperado identificador na atribuição");
        consumir(TokenType.IGUAL, "Esperado '=' na atribuição");
        Expressao expressao = parseExpressao();
        if (consumirPontoVirgula) {
            consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após a atribuição");
        }
        return new NoAtribuicao(idToken.getValor(), expressao, idToken.getLinha(), idToken.getColuna());
    }

    private Comando parseSe() {
        Token seToken = consumir(TokenType.SE, "Esperado 'se'");
        consumir(TokenType.ABRE_PAREN, "Esperado '(' após 'se'");
        Expressao condicao = parseExpressao();
        consumir(TokenType.FECHA_PAREN, "Esperado ')' após a condição do 'se'");
        NoBloco blocoSe = parseBloco();
        NoBloco blocoSenao = null;
        if (checar(TokenType.SENAO)) {
            avancar();
            blocoSenao = parseBloco();
        }
        return new NoSe(condicao, blocoSe, blocoSenao, seToken.getLinha(), seToken.getColuna());
    }

    private Comando parseEnquanto() {
        Token enquantoToken = consumir(TokenType.ENQUANTO, "Esperado 'enquanto'");
        consumir(TokenType.ABRE_PAREN, "Esperado '(' após 'enquanto'");
        Expressao condicao = parseExpressao();
        consumir(TokenType.FECHA_PAREN, "Esperado ')' após a condição do 'enquanto'");
        NoBloco bloco = parseBloco();
        return new NoEnquanto(condicao, bloco, enquantoToken.getLinha(), enquantoToken.getColuna());
    }

    private Comando parsePara() {
        Token paraToken = consumir(TokenType.PARA, "Esperado 'para'");
        consumir(TokenType.ABRE_PAREN, "Esperado '(' após 'para'");
        Comando inicializacao = parseInicializacaoPara();
        consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após a inicialização do 'para'");
        Expressao condicao = parseExpressao();
        consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após a condição do 'para'");
        NoAtribuicao atribuicao = parseAtribuicao(false);
        consumir(TokenType.FECHA_PAREN, "Esperado ')' após o 'para'");
        NoBloco bloco = parseBloco();
        return new NoPara(inicializacao, condicao, atribuicao, bloco, paraToken.getLinha(), paraToken.getColuna());
    }

    private Comando parseInicializacaoPara() {
        switch (atual().getTipo()) {
            case INTEIRO:
            case REAL:
            case TEXTO:
            case LOGICO:
                return parseDeclaracao(false);
            case ID:
                return parseAtribuicao(false);
            default:
                throw erroToken("Esperada inicialização do 'para' (declaração ou atribuição)");
        }
    }

    private Comando parseLeitura() {
        Token leiaToken = consumir(TokenType.LEIA, "Esperado 'leia'");
        consumir(TokenType.ABRE_PAREN, "Esperado '(' após 'leia'");
        Token idToken = consumir(TokenType.ID, "Esperado identificador em 'leia'");
        consumir(TokenType.FECHA_PAREN, "Esperado ')' após identificador em 'leia'");
        consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após 'leia'");
        return new NoLeia(idToken.getValor(), leiaToken.getLinha(), leiaToken.getColuna());
    }

    private Comando parseEscrita() {
        Token escrevaToken = consumir(TokenType.ESCREVA, "Esperado 'escreva'");
        consumir(TokenType.ABRE_PAREN, "Esperado '(' após 'escreva'");
        Expressao expressao = parseExpressao();
        consumir(TokenType.FECHA_PAREN, "Esperado ')' após a expressão em 'escreva'");
        consumir(TokenType.PONTO_VIRGULA, "Esperado ';' após 'escreva'");
        return new NoEscreva(expressao, escrevaToken.getLinha(), escrevaToken.getColuna());
    }

    private NoBloco parseBloco() {
        consumir(TokenType.ABRE_CHAVE, "Esperado '{' para iniciar o bloco");
        List<Comando> comandos = new ArrayList<>();
        while (!checar(TokenType.FECHA_CHAVE)) {
            if (checar(TokenType.EOF)) {
                throw erroToken("Bloco não terminado, esperado '}'");
            }
            comandos.add(parseComando());
        }
        consumir(TokenType.FECHA_CHAVE, "Esperado '}' para fechar o bloco");
        return new NoBloco(comandos);
    }

    private Expressao parseExpressao() {
        Expressao esquerda = parseExpressaoAritmetica();
        if (ehOperadorRelacional(atual().getTipo())) {
            Token operador = avancar();
            Expressao direita = parseExpressaoAritmetica();
            return new NoOperacaoBinaria(operador.getTipo(), operador.getValor(), esquerda, direita,
                    operador.getLinha(), operador.getColuna());
        }
        return esquerda;
    }

    private Expressao parseExpressaoAritmetica() {
        Expressao esquerda = parseTermo();
        while (checar(TokenType.MAIS) || checar(TokenType.MENOS)) {
            Token operador = avancar();
            Expressao direita = parseTermo();
            esquerda = new NoOperacaoBinaria(operador.getTipo(), operador.getValor(), esquerda, direita,
                    operador.getLinha(), operador.getColuna());
        }
        return esquerda;
    }

    private Expressao parseTermo() {
        Expressao esquerda = parseFatorExp();
        while (checar(TokenType.MULT) || checar(TokenType.DIV)
                || checar(TokenType.DIV_INTEIRA) || checar(TokenType.MOD)) {
            Token operador = avancar();
            Expressao direita = parseFatorExp();
            esquerda = new NoOperacaoBinaria(operador.getTipo(), operador.getValor(), esquerda, direita,
                    operador.getLinha(), operador.getColuna());
        }
        return esquerda;
    }

    private Expressao parseFatorExp() {
        Expressao base = parseBase();
        if (checar(TokenType.POT)) {
            Token operador = avancar();
            Expressao direita = parseFatorExp();
            return new NoOperacaoBinaria(operador.getTipo(), operador.getValor(), base, direita,
                    operador.getLinha(), operador.getColuna());
        }
        return base;
    }

    private Expressao parseBase() {
        Token token = atual();
        switch (token.getTipo()) {
            case NUM_INT:
                avancar();
                return new NoLiteralInt(Integer.parseInt(token.getValor()));
            case NUM_REAL:
                avancar();
                return new NoLiteralReal(Double.parseDouble(token.getValor()));
            case TEXTO_LITERAL:
                avancar();
                return new NoLiteralTexto(token.getValor());
            case VERDADEIRO:
                avancar();
                return new NoLiteralLogico(true);
            case FALSO:
                avancar();
                return new NoLiteralLogico(false);
            case ID:
                avancar();
                return new NoIdentificador(token.getValor(), token.getLinha(), token.getColuna());
            case ABRE_PAREN:
                avancar();
                Expressao expressao = parseExpressao();
                consumir(TokenType.FECHA_PAREN, "Esperado ')' para fechar a expressão");
                return expressao;
            default:
                throw erroToken("Esperado um valor (número, texto, identificador ou '(')");
        }
    }

    private boolean ehOperadorRelacional(TokenType tipo) {
        return tipo == TokenType.IGUAL_IGUAL || tipo == TokenType.DIFERENTE
                || tipo == TokenType.MAIOR || tipo == TokenType.MENOR
                || tipo == TokenType.MAIOR_IGUAL || tipo == TokenType.MENOR_IGUAL;
    }

    private Token atual() {
        return tokens.get(pos);
    }

    private boolean checar(TokenType tipo) {
        return atual().getTipo() == tipo;
    }

    private Token avancar() {
        Token token = tokens.get(pos);
        if (token.getTipo() != TokenType.EOF) {
            pos++;
        }
        return token;
    }

    private Token consumir(TokenType tipoEsperado, String mensagemErro) {
        if (checar(tipoEsperado)) {
            return avancar();
        }
        throw erroToken(mensagemErro);
    }

    private ErroSintatico erroToken(String mensagem) {
        Token token = atual();
        String detalhe = mensagem + " (encontrado: " + token.getTipo() + " '" + token.getValor() + "')";
        return new ErroSintatico(detalhe, token.getLinha(), token.getColuna());
    }
}
