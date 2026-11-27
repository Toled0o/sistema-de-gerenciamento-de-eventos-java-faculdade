# Kanban do grupo

O software de gestão é o GitHub Issues. As etiquetas representam as etapas;
não foi criado um quadro GitHub Projects nem um Trello externo.

## Fluxo

**Backlog → Em andamento → Revisão → Concluído**

| Etapa | Etiqueta | Como usar |
| --- | --- | --- |
| Backlog | kanban:backlog | Planejado, sem responsável confirmado |
| Em andamento | kanban:em-andamento | Integrante assumiu e está fazendo |
| Revisão | kanban:revisao | Outro integrante precisa testar/revisar |
| Concluído | kanban:concluido | Entrega verificada, com evidência |

## Tarefas reais

| Issue | Tarefa | Estado |
| --- | --- | --- |
| [#1](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/1) | Implementar modelos e regras de eventos e inscrições | Concluído |
| [#2](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/2) | Garantir carga única e operações em memória | Concluído |
| [#3](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/3) | Implementar menu, validações e testes | Concluído |
| [#4](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/4) | Documentar UML, mockups e estudo para apresentação | Concluído |
| [#5](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/5) | Revisar o código em grupo e distribuir responsabilidades | Backlog |
| [#6](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/6) | Confirmar integrantes, tema e orientações com o professor | Backlog |
| [#7](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues/7) | Ensaiar apresentação e preparar entrega no AVA | Backlog |

## Como o grupo usa

1. Escolha uma tarefa aberta, combine um responsável e registre no corpo da issue.
2. Troque a etiqueta para em-andamento e remova a anterior.
3. Ao terminar, registre o commit/PR e mova para revisão.
4. Após revisão/teste, use concluido e feche a issue.
5. Não declare contribuição ou participação que não ocorreu.

[Pendências](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues) · [Concluídas](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/issues?q=is%3Aissue+is%3Aclosed) · [Commits](https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/commits/main/)

## Estimativa de trabalho — referência de 20 horas

| Bloco | Estimativa |
| --- | --- |
| Especificação e planejamento | 2 h |
| Modelos e herança | 3 h |
| Regras de negócio | 5 h |
| Persistência | 3 h |
| Menu/validações | 3 h |
| Testes/documentação | 2 h |
| Ensaio e ajustes | 2 h |

São estimativas de planejamento, não horas efetivamente cumpridas pelos integrantes.
