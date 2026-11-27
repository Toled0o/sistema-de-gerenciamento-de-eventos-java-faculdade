# Diagrama de classes

![Visão UML do sistema](../assets/diagrama-classes.svg)

O diagrama Mermaid abaixo detalha os mesmos elementos. Setas de herança apontam
para a classe base; tracejado com triângulo representa implementação de interface.
A fonte também está em diagrama-classes.mmd.

~~~mermaid
classDiagram
    Evento <|-- EventoOnline
    RepositorioDados <|.. RepositorioArquivo
    Aplicacao ..> RepositorioArquivo : cria
    Aplicacao ..> SistemaEventos : cria
    Aplicacao ..> MenuConsole : cria
    MenuConsole --> SistemaEventos : solicita operações
    SistemaEventos --> RepositorioDados : carga inicial e salvar
    SistemaEventos *-- DadosSistema : mantém na memória
    SistemaEventos ..> RegraNegocioException : lança
    DadosSistema "1" *-- "0..*" Evento : contém
    DadosSistema "1" *-- "0..*" Participante : contém
    DadosSistema "1" *-- "0..*" Inscricao : contém
    Inscricao "0..*" --> "1" Evento : eventoId
    Inscricao "0..*" --> "1" Participante : participanteId
    RuntimeException <|-- RegraNegocioException

    class Aplicacao {
        +main(args) void
    }
    class MenuConsole {
        -SistemaEventos sistema
        -Scanner entrada
        -PrintStream saida
        +executar() void
    }
    class SistemaEventos {
        -RepositorioDados repositorio
        -DadosSistema dados
        -boolean alterado
        +cadastrarEvento(...) Evento
        +editarEvento(...) void
        +cadastrarParticipante(...) Participante
        +editarParticipante(...) void
        +inscrever(eventoId, participanteId) Inscricao
        +cancelarInscricao(id) void
        +totalAtivas(eventoId) int
        +vagasDisponiveis(eventoId) int
        +salvar() void
    }
    class RepositorioDados {
        <<interface>>
        +carregar() DadosSistema
        +salvar(dados) void
    }
    class RepositorioArquivo {
        -Path caminho
        +carregar() DadosSistema
        +salvar(dados) void
    }
    class DadosSistema {
        -List~Evento~ eventos
        -List~Participante~ participantes
        -List~Inscricao~ inscricoes
    }
    class Evento {
        -int id
        -String titulo
        -LocalDateTime dataHora
        -int capacidade
        -String local
        +getDescricaoLocal() String
    }
    class EventoOnline {
        -String link
        +getDescricaoLocal() String
    }
    class Participante {
        -int id
        -String nome
        -String email
    }
    class Inscricao {
        -int id
        -int eventoId
        -int participanteId
        -LocalDateTime criadaEm
        -boolean ativa
        +cancelada() Inscricao
    }
    class RegraNegocioException {
        +RegraNegocioException(mensagem)
    }
~~~

## Como ler

- Sinal **-**: atributo privado. Sinal **+**: membro público.
- EventoOnline especializa Evento.
- RepositorioArquivo realiza o contrato RepositorioDados.
- As três coleções compõem o estado de DadosSistema.
- Inscricao guarda ids; as associações representam referências lógicas, não campos
  que guardam objetos Evento/Participante diretamente.
- Os modelos serializáveis também implementam Serializable (interface marcadora da biblioteca Java).
- RegraNegocioException herda RuntimeException, da biblioteca Java.

Getters, setters, construtores e métodos de identidade foram omitidos do desenho
para legibilidade; estão no código. Este é um diagrama de projeto, não uma listagem
completa de todos os métodos.
