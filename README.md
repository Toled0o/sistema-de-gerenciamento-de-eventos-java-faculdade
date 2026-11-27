<div align="center">

![Sistema de eventos e inscrições](assets/banner.svg)

# Sistema de Gerenciamento de Eventos Java Faculdade

**Java, orientação a objetos e dados trabalhados na memória.**

[![Testes Java](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/actions/workflows/java.yml/badge.svg)](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/actions/workflows/java.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Interface](https://img.shields.io/badge/interface-terminal-2563eb)

Trabalho de Laboratório de Programação II · Ciência da Computação · 2º período

</div>

## Comece por aqui

1. **Usar:** siga a instalação abaixo.
2. **Estudar:** leia [COMECE-AQUI](docs/COMECE-AQUI.md), depois o [guia do código](docs/GUIA-DE-ESTUDO.md).
3. **Apresentar:** ensaie o [roteiro com demonstração](docs/APRESENTACAO.md).
4. **Conferir a entrega:** use a [matriz dos requisitos](docs/REQUISITOS.md).
5. **Organizar o grupo:** veja o [Kanban](docs/KANBAN.md).
6. **Ler offline/imprimir:** [relatório do projeto em PDF](docs/RELATORIO.pdf) e [guia de estudo em PDF](docs/GUIA-DE-ESTUDO.pdf).

## Funcionalidades

- Cadastrar, listar, buscar, editar e remover eventos sem histórico.
- Eventos presenciais e online usando herança e polimorfismo.
- Cadastrar, listar, editar e remover participantes sem histórico.
- Inscrever, cancelar, conferir vagas, histórico e relatório por evento.
- Impedir inscrições duplicadas, lotação e redução indevida da capacidade.
- Validar números, datas reais, e-mail, link e existência dos cadastros.
- Recuperar objetos ao reabrir, sem banco de dados.

## A regra mais importante do trabalho

> O arquivo não é o local de trabalho do programa: guarda uma cópia persistente dos objetos.

**Abrir:** arquivo → objetos e listas na memória.  
**Usar:** cadastros, consultas, edições e inscrições → somente memória.  
**Salvar ou sair:** objetos na memória → arquivo.

SistemaEventos lê uma vez no construtor. Os métodos de negócio não chamam o
repositório. Somente salvar() grava. MenuConsole não abre arquivos.

O teste testarRegrasEMemoria utiliza um repositório espião: depois das operações,
confere **1 carga e 0 gravações**. Após salvar, confere **1 gravação**.
[Entenda com exemplos](docs/MEMORIA-E-ARQUIVO.md).

## Baixar a versão completa

[Baixar ZIP com código, PDFs e JAR](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/releases/download/v1.0.0/projeto-completo.zip) · [Todos os arquivos da versão 1.0.0](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/releases/tag/v1.0.0)

## Instalação no Windows

Instale um **JDK 17 ou superior**, como o [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=17),
e configure JAVA_HOME para a pasta do JDK. **Java 8/JRE sozinho não compila este projeto.**

No computador do Murilo, os scripts também procuram o JDK preparado em
%LOCALAPPDATA%\FerramentasEstudo\jdk17. Essa alternativa é local: os colegas
precisam instalar seu próprio JDK. O projeto não muda o Java padrão do computador.

No GitHub: **Code → Download ZIP**, extraia a pasta e dê dois cliques em:

| Arquivo | Para que serve |
| --- | --- |
| executar.bat | Compila e abre o sistema com base normal, inicialmente vazia |
| demonstracao.bat | Usa uma base separada com nomes fictícios e eventos de exemplo |
| testar.bat | Compila e executa os testes automatizados |

A compilação cria dist/sistema-eventos.jar. Não precisa de Maven, Gradle,
bibliotecas externas, servidor ou internet durante o uso.

### Pelo terminal

~~~powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/compilar.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/executar.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/executar.ps1 -Demo
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/testar.ps1
~~~

ExecutionPolicy vale só para esse processo, sem mudar a política global do Windows.

Em qualquer sistema com JDK 17, após compilar:

~~~text
java -Dfile.encoding=UTF-8 -jar dist/sistema-eventos.jar
java -Dfile.encoding=UTF-8 -jar dist/sistema-eventos.jar --dados dados/outra-base.dat
~~~

Para compilar em Linux/macOS, use os comandos do [workflow](.github/workflows/java.yml).

## Menu

~~~text
=== SISTEMA DE EVENTOS E INSCRIÇÕES ===
1 - Eventos
2 - Participantes
3 - Inscrições e relatório
4 - Salvar
0 - Salvar e sair
[Há alterações apenas na memória]
~~~

[Mockups](docs/MOCKUPS.md) · [Diagrama de classes](docs/DIAGRAMA-DE-CLASSES.md)

## Dados e salvamento

- Base normal: dados/eventos.dat. Demonstração: dados/demonstracao.dat.
- São objetos Java serializados, não planilhas para editar manualmente.
- Para transportar a base, feche normalmente e copie o arquivo .dat.
- A pasta dados/ não vai ao GitHub: cada colega tem a própria base.
- O salvamento escreve um temporário e depois substitui o arquivo anterior.
- Arquivo inválido é rejeitado e preservado; não há início silencioso com base vazia.
- Fechar à força antes de salvar pode perder alterações. Use a opção **0**.
- Duas instâncias não podem trabalhar no mesmo arquivo simultaneamente.

## Organização

~~~text
src/br/edu/eventos/
  Aplicacao.java     ← início e montagem dos objetos
  modelo/            ← Evento, EventoOnline, Participante, Inscricao, DadosSistema
  servico/           ← SistemaEventos e RegraNegocioException
  persistencia/      ← RepositorioDados e RepositorioArquivo
  ui/                ← MenuConsole
tests/               ← dados fictícios e arquivos temporários
scripts/             ← compilar, executar e testar
docs/                ← requisitos, UML, mockups, estudo e apresentação
assets/              ← ilustrações da documentação
~~~

São **10 classes de produção e uma interface**, em cinco pacotes contando o pacote
da aplicação. Cada classe tem comentário, toString, equals e hashCode.
Modelos expõem getters e os setters necessários.

## Grupo e GitHub

As etiquetas kanban:backlog, kanban:em-andamento, kanban:revisao e
kanban:concluido representam o fluxo no GitHub Issues.
Veja [KANBAN](docs/KANBAN.md) e [EQUIPE](docs/EQUIPE.md).

A divisão sugerida não é um registro de contribuição já realizada. Cada colega
deve assumir, estudar, testar e registrar o que realmente fez.

~~~text
git clone https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade.git
cd sistema-eventos-inscricoes-java
~~~

Antes de editar, use git pull. Trabalhe em branch e abra pull request.
O dono pode convidar integrantes em **Settings → Collaborators**; ler/clonar é público.

## Validação e escopo

A suíte passou com **49 verificações**, no Windows e no GitHub Actions (Linux).
[Detalhes da validação](docs/VALIDACAO.md).

A suíte verifica regras, memória, persistência entre sessões, arquivos inválidos,
falha de gravação e entradas do menu. Não exige dados pessoais.

Projeto acadêmico: sem pagamento, login, banco de dados, certificado ou inscrição
pela internet. O link cadastrado não cria uma reunião online.

Confirmem quantidade de integrantes, datas da turma e aceitação do GitHub Issues
no lugar do exemplo Trello. [Veja os pontos do enunciado](docs/REQUISITOS.md).

**Responsável pelo repositório:** Murilo Siqueira Toledo · [Toled0o](https://github.com/Toled0o).
Preencher demais integrantes e contribuições em EQUIPE.
