# Especificação Formal da Gramática — Linguagem `.mz`

Notação: `'literal'` = token terminal; `<NAO_TERMINAL>` = regra; `|` = alternativa; `ε` = produção vazia.

### Estrutura Raiz e Blocos

```text
<PROGRAMA> ::= <LISTA_CMDS>
<LISTA_CMDS> ::= <CMD> <LISTA_CMDS> | ε
<BLOCO> ::= '{' <LISTA_CMDS> '}'
<TIPO> ::= 'inteiro' | 'real' | 'texto' | 'logico'
```

### Comandos

```text
<CMD> ::= <CMD_DECLARACAO> | <CMD_ATRIBUICAO> | <CMD_SE> | <CMD_ENQUANTO> | <CMD_PARA> | <CMD_LEITURA> | <CMD_ESCRITA>

<CMD_DECLARACAO> ::= <TIPO> <ID> '=' <EXP> ';'
<CMD_ATRIBUICAO> ::= <ID> '=' <EXP> ';'

<CMD_SE> ::= 'se' '(' <EXP> ')' <BLOCO> <CMD_SE_FIM>
<CMD_SE_FIM> ::= 'senao' <BLOCO> | ε

<CMD_ENQUANTO> ::= 'enquanto' '(' <EXP> ')' <BLOCO>

<CMD_PARA> ::= 'para' '(' <INICIALIZACAO_PARA> ';' <EXP> ';' <ATRIBUICAO_PARA> ')' <BLOCO>
<INICIALIZACAO_PARA> ::= <TIPO> <ID> '=' <EXP> | <ID> '=' <EXP>
<ATRIBUICAO_PARA> ::= <ID> '=' <EXP>

<CMD_LEITURA> ::= 'leia' '(' <ID> ')' ';'
<CMD_ESCRITA> ::= 'escreva' '(' <EXP> ')' ';'
```

### Expressões e Precedência de Operadores

```text
<EXP> ::= <EXP_ARITMETICA> <EXP_RELACIONAL_LINHA>
<EXP_RELACIONAL_LINHA> ::= <OP_RELACIONAL> <EXP_ARITMETICA> | ε

<EXP_ARITMETICA> ::= <TERMO> <EXP_ARITMETICA_LINHA>
<EXP_ARITMETICA_LINHA> ::= '+' <TERMO> <EXP_ARITMETICA_LINHA>
                         | '-' <TERMO> <EXP_ARITMETICA_LINHA>
                         | ε

<TERMO> ::= <FATOR_EXP> <TERMO_LINHA>
<TERMO_LINHA> ::= '*' <FATOR_EXP> <TERMO_LINHA>
                | '/' <FATOR_EXP> <TERMO_LINHA>
                | '//' <FATOR_EXP> <TERMO_LINHA>
                | '%' <FATOR_EXP> <TERMO_LINHA>
                | ε

<FATOR_EXP> ::= <BASE> <FATOR_EXP_LINHA>
<FATOR_EXP_LINHA> ::= '^' <FATOR_EXP> | ε

<BASE> ::= <NUM_INT>
         | <NUM_REAL>
         | <TEXTO_LITERAL>
         | <LOGICO_LITERAL>
         | <ID>
         | '(' <EXP> ')'

<OP_RELACIONAL> ::= '==' | '!=' | '>' | '<' | '>=' | '<='
<LOGICO_LITERAL> ::= 'verdadeiro' | 'falso'
```

### Tokens Folha (Léxico)

```text
<ID> ::= [a-zA-Z]+ [a-zA-Z0-9_]*
<NUM_INT> ::= [0-9]+
<NUM_REAL> ::= [0-9]+ '.' [0-9]+
<TEXTO_LITERAL> ::= '"' <CARACTERE_SEM_ASPAS_OU_QUEBRA_DE_LINHA>* '"'
```

### Palavras Reservadas

```text
'inteiro' | 'real' | 'texto' | 'logico'
| 'se' | 'senao' | 'enquanto' | 'para'
| 'leia' | 'escreva'
| 'verdadeiro' | 'falso'
```

### Operadores e Delimitadores

```text
'+' | '-' | '*' | '/' | '//' | '%' | '^'
| '=' | '==' | '!=' | '>' | '<' | '>=' | '<='
| '(' | ')' | '{' | '}' | ';'
```
