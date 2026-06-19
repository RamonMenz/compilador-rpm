# Compilador RPM — Transpilador de Linguagem Customizada para C

Compilador escrito em **Java puro** (sem ANTLR, Flex, Bison ou qualquer gerador de parser) que lê uma linguagem própria, em português estruturado (estilo C/Java), e gera código equivalente em **C**.

O pipeline completo é dividido em cinco fases:

1. **Lexer** — converte o código-fonte em uma lista de tokens.
2. **Parser** — monta uma Árvore de Sintaxe Abstrata (AST) usando análise preditiva descendente (Recursive Descent / LL(1)).
3. **Análise Semântica** — valida tipos, escopos e uso de variáveis percorrendo a AST.
4. **Gerador de Código C** — percorre a AST validada e emite um arquivo `.c`.
5. **Compilação Nativa** — invoca o `gcc` instalado no sistema automaticamente, transformando o `.c` gerado em um binário executável nativo, sem o usuário precisar rodar o GCC manualmente.

Além da CLI, o projeto inclui uma **IDE visual em Java Swing**, pensada como ferramenta educacional para visualizar cada fase do compilador (tokens, AST, tabela de símbolos e código C) em tempo real.

## Funcionalidades suportadas

- **Tipos primitivos**: `inteiro` (int), `real` (float), `texto` (char[]), `logico` (bool).
- **Declaração e atribuição**: `inteiro x = 10;`, `x = x + 1;`.
- **Estruturas de controle**: `se` / `senao`, `enquanto`, `para`.
- **Entrada e saída**: `leia(variavel);`, `escreva(expressao);`.
- **Operadores aritméticos**: `+`, `-`, `*`, `/`, `//` (divisão inteira), `%` (resto), `^` (potência).
- **Operadores relacionais**: `==`, `!=`, `>`, `<`, `>=`, `<=`.
- **Escopos aninhados**: variáveis declaradas dentro de um bloco (`se`, `enquanto`, `para`) não vazam para o escopo externo.
- **Mensagens de erro com linha e coluna** para falhas léxicas, sintáticas e semânticas.

## 📖 Especificação Formal da Gramática (BNF)

As regras de produção completas da linguagem `.mz` — palavras reservadas, operadores e a derivação de comandos e expressões em notação EBNF — estão documentadas separadamente em [GRAMMAR.md](GRAMMAR.md).

## Pré-requisitos

- **JDK 21+** e **Maven** para compilar e rodar o projeto Java.
- **GCC instalado e disponível no `PATH`** para a geração automática do binário nativo:
  - **Windows**: instale o [MinGW-w64](https://www.mingw-w64.org/) (ou MSYS2/Code::Blocks com MinGW embutido) e garanta que a pasta `bin` do MinGW esteja no `PATH`, contendo `gcc.exe`.
  - **Linux**: instale o pacote `build-essential` (ex: `sudo apt install build-essential` no Ubuntu/Debian).
  - **macOS**: instale as Command Line Tools (`xcode-select --install`).

  Se o GCC não estiver disponível, o compilador ainda gera o arquivo `.c` dentro de `out/` normalmente, apenas avisa em **amarelo** que o binário nativo não pôde ser criado.

## Como compilar e usar a CLI

O projeto usa **Maven**. Na raiz do projeto:

```bash
# Compilar o projeto e empacotar em um .jar executável
mvn package

# Rodar o compilador sobre um arquivo-fonte da nossa linguagem (extensão .mz obrigatória)
java -jar target/compilador-1.0.0.jar caminho/para/programa.mz
```

O compilador só aceita arquivos com extensão **`.mz`**. Se o argumento não terminar em `.mz`, a CLI aborta e imprime em **amarelo**: `Uso: java Main <arquivo.mz>`.

Se tudo estiver correto, a CLI:

1. Imprime em **verde** a confirmação de que o código foi transpilado para `out/<nome_do_arquivo>.c`.
2. Invoca o `gcc` automaticamente (`gcc out/<nome>.c -o out/<nome_do_executavel> -lm`) e, em caso de sucesso, imprime em **verde** o nome do binário nativo gerado dentro de `out/` (com `.exe` no Windows).

Erros léxicos, sintáticos ou semânticos são impressos em **vermelho**, com a linha e coluna do problema, e abortam o pipeline antes de chamar o GCC. Falhas de compilação do GCC (erro de geração de C, hipoteticamente) também aparecem em vermelho. Rodar **sem argumentos** abre a IDE gráfica em vez da CLI (veja a seção [Usando a IDE visual](#usando-a-ide-visual)).

### Organização da saída (pasta `out/`)

Todos os artefatos gerados — o `.c` transpilado e o binário nativo — ficam organizados dentro da pasta `out/` na raiz do projeto, nomeados a partir do arquivo `.mz` de entrada. Por exemplo, compilar `meu_script.mz` produz `out/meu_script.c` e `out/meu_script.exe` (ou `out/meu_script` no Linux/macOS). A pasta `out/` é criada automaticamente se não existir e está no `.gitignore`, então a raiz do projeto não é mais "suja" com arquivos gerados.

## Usando a IDE visual

Rodar o `.jar` **sem nenhum argumento** abre uma IDE gráfica (Java Swing) em vez da CLI:

```bash
java -jar target/compilador-1.0.0.jar
```

A IDE tem um visual **moderno e centralizado**, sem barra de menus — todas as ações ficam disponíveis em uma única barra de ferramentas no topo, com botões "chapados" (flat), ícones Unicode, cursor de "mãozinha" ao passar o mouse e suporte a **troca de tema Claro/Escuro em tempo real**, tudo construído apenas com recursos nativos do Swing (sem bibliotecas de UI de terceiros). A janela é dividida em:

- **Esquerda**: editor de código-fonte (fonte monoespaçada, ex. Consolas/Courier New, tamanho 14) onde você escreve um programa na nossa linguagem.
- **Direita**: um painel com abas mostrando o "raio-X" do compilador — *📝 Tokens*, *🌳 AST*, *📊 Tabela* e *⚙️ C Gerado*.
- **Inferior**: console com mensagens de progresso (azul), sucesso (verde), avisos (amarelo) e erros (vermelho), além da saída (`stdout`) do programa compilado.

Toda a janela tem um leve espaçamento (padding) nas bordas para o conteúdo não colar nas laterais.

### Barra de ferramentas unificada

A antiga barra de menus foi removida — todas as ações de arquivo e compilação agora são botões na mesma barra, da esquerda para a direita:

- **📂 Abrir**: mostra um seletor de arquivos filtrado para `.mz`, carrega o conteúdo escolhido no editor e guarda o caminho como o "arquivo atual" (refletido no título da janela).
- **💾 Salvar**: grava o conteúdo do editor diretamente no arquivo atual. Se nenhum arquivo estiver associado ainda (programa novo), cai automaticamente na lógica de "Salvar Como".
- **📝 Salvar Como**: abre o seletor de arquivos para escolher local/nome, força a extensão `.mz` caso o usuário não a digite, grava o arquivo e passa a tratá-lo como o arquivo atual.
- **▶️ Compilar e Rodar**: roda o código do editor por todo o pipeline (Lexer → Parser → Semântico → GeradorC → GCC), preenche as quatro abas à direita e, se tudo compilar, executa o binário nativo gerado e mostra a saída no console. Se houver erro léxico, sintático ou semântico, o processo é interrompido, o erro aparece em vermelho no console e a aba de Código C **não** é atualizada. Antes de executar, o `.exe` é resolvido para seu **caminho absoluto** e marcado como executável; caso o sistema operacional negue a execução logo após a compilação (comum quando o antivírus está varrendo o arquivo recém-criado), a IDE tenta novamente até 4 vezes com 500ms de intervalo antes de exibir um aviso amigável pedindo para rodar o binário manualmente a partir da pasta `out/`.
- **🗑 Limpar**: apaga o editor, todas as abas, o console e esquece o arquivo atualmente aberto (volta ao estado "novo").
- **🌓 Alternar Tema**: troca entre os temas Claro e Escuro instantaneamente, sem precisar reiniciar a IDE (veja a seção seguinte).

O botão **Compilar e Rodar** depende do arquivo atual estar definido: se o código ainda não foi salvo, a IDE pergunta se deseja salvar agora (acionando "Salvar Como" automaticamente) antes de iniciar o pipeline; se já houver um arquivo atual, ele é salvo silenciosamente antes de compilar. Isso garante que `out/<nome>.c` e `out/<nome_do_executavel>` sejam gerados com o mesmo nome do arquivo `.mz` de origem, exatamente como a CLI.

A IDE usa os mesmos `Lexer`, `Parser`, `AnalisadorSemantico`, `GeradorC` e `CompiladorNativo` da CLI — nenhuma lógica de compilação foi duplicada, apenas exposta em formato de texto para preencher as abas.

### Tema Claro/Escuro dinâmico

A IDE abre no **Modo Escuro** por padrão (fundo principal `#2B2B2B`, fundo do editor/console `#1E1E1E`, texto branco, botões `#3C3F41`). Clicando em **🌓 Alternar Tema**, todos os componentes — editor, abas, console, painéis e os próprios botões da barra de ferramentas — mudam instantaneamente para o **Modo Claro** (fundo principal `#F0F0F0`, fundo do editor/console branco, texto preto, botões `#DCDCDC`), e vice-versa. A troca é feita repintando os componentes em tempo real, sem fechar ou recriar a janela. Apenas as caixas de diálogo nativas do sistema operacional (como o seletor de arquivos `JFileChooser`) mantêm a aparência padrão do SO.

### Atalhos de teclado

Como não há mais barra de menus, os atalhos abaixo são registrados diretamente no painel principal da janela via `InputMap`/`ActionMap` (`WHEN_IN_FOCUSED_WINDOW`), funcionando a qualquer momento, mesmo com o foco no editor de código:

| Atalho | Ação |
| --- | --- |
| `Ctrl+S` | Aciona **Salvar** (cai em "Salvar Como" se o arquivo ainda não tiver sido salvo). |
| `Ctrl+O` | Aciona **Abrir**. |
| `F5` | Aciona **Compilar e Rodar**. |

Em macOS, `Ctrl+S`/`Ctrl+O` são automaticamente mapeados para `Cmd+S`/`Cmd+O` (a máscara de tecla é resolvida via `Toolkit.getMenuShortcutKeyMaskEx()`).

### Rodando os testes automatizados

```bash
mvn test
```

A suíte cobre as cinco fases do compilador: `LexerTest`, `ParserTest`, `SemanticoTest`, `GeradorCTest` e `CompiladorNativoTest`. A `IDE` em si é uma camada visual fina sobre essas mesmas classes e é validada manualmente (abrindo a janela e compilando exemplos), já que interface gráfica não é coberta por testes automatizados nesta suíte.

## Compilando o código C gerado manualmente (opcional)

Embora a CLI já gere o binário automaticamente, o arquivo `out/<nome>.c` continua sendo um C válido e pode ser compilado manualmente a qualquer momento. Como ele usa `pow` (e eventualmente `fmod`) de `<math.h>`, é necessário linkar a biblioteca matemática com a flag `-lm`:

```bash
gcc -o out/meu_script out/meu_script.c -lm
./out/meu_script
```

## Exemplos de código na linguagem

### Exemplo 1 — Fatorial de um número

```
inteiro n = 5;
inteiro fatorial = 1;
inteiro i = 1;

enquanto (i <= n) {
    fatorial = fatorial * i;
    i = i + 1;
}

escreva(fatorial);
```

### Exemplo 2 — Listagem de números com `para`

```
para (inteiro i = 1; i <= 10; i = i + 1) {
    se (i % 2 == 0) {
        escreva(i);
    }
}
```

Esse segundo exemplo lista todos os números pares entre 1 e 10, demonstrando o laço `para`, o operador `%` e a estrutura condicional `se`. Mais arquivos `.mz` de exemplo, usados nos testes e nas demonstrações da IDE, estão na pasta [`examples/`](examples/).
