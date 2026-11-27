# Especificação e matriz de atendimento

## Problema

A organização de eventos precisa controlar pessoas, inscrições e vagas.
O sistema centraliza cadastros e evita lotação e duplicidade, recuperando os
objetos após fechar e reabrir. Interface local de terminal, não um site multiusuário.

## Requisitos funcionais

| Código | Requisito | Implementação |
| --- | --- | --- |
| RF01 | Gerenciar eventos, com busca por título | SistemaEventos e menu Eventos |
| RF02 | Diferenciar presencial/online | Evento e EventoOnline |
| RF03 | Gerenciar participantes | Serviço e menu Participantes |
| RF04 | Inscrever pessoa existente em evento existente | inscrever |
| RF05 | Cancelar, liberar vaga e manter histórico | cancelarInscricao |
| RF06 | Consultar histórico e relatório por evento | Menu Inscrições |
| RF07 | Salvar/recuperar objetos | RepositorioArquivo |
| RF08 | Validar entradas e mostrar erros claros | Modelos, serviço e menu |
| RF09 | Trabalhar sobre coleções em memória | DadosSistema e SistemaEventos |

## Matriz do PDF

Referência: PDF do professor, páginas 3 e 4, lido localmente.
O PDF original não foi publicado no repositório.

| Exigência | Evidência |
| --- | --- |
| JAVA | Aplicação em Java 17, sem frameworks |
| Especificação | Este documento e REGRAS-DE-NEGOCIO |
| Mockups | MOCKUPS.md e imagem |
| Diagrama de classes/UML | DIAGRAMA-DE-CLASSES.md, Mermaid e SVG |
| Gerenciamento/processo | Kanban com GitHub Issues e etiquetas |
| Classes comentadas | JavaDoc nas dez classes de produção |
| Mínimo quatro classes | Dez classes e uma interface |
| toString e equals em todas | Implementados; hashCode acompanha equals |
| Getters/setters necessários | Modelos; id não tem setter |
| Herança | EventoOnline extends Evento |
| Objetos em arquivo | Serializable e fluxos de objetos Java |
| Estado recuperado ao reabrir | Carga no início e teste real de reabertura |
| Menu claro | Principal com quatro opções e submenus |
| Entradas testadas | Testes do menu e validações |
| Pelo menos dois packages | Aplicação, modelo, serviço, persistência e UI |
| Bônus: erros | Exceções, carga inválida, falha ao salvar e mensagens |
| Bônus: elementos adicionais | Interface, testes, Actions, filtro de objetos e trava de arquivo |

## Complementos informados pelo aluno

1. **Regras de negócio do tema:** vagas, duplicidade, datas, cancelamento e histórico.
2. **Não manipular dados no arquivo durante as operações:** uma carga inicial,
   listas em memória e salvamento explícito/final. Teste espião comprova 1 carga
   e 0 gravações durante as operações.

## Não funcionais

- JDK 17+, sem dependências externas.
- UTF-8 e mensagens em português.
- Dados pessoais fora do Git.
- Separar interface, regras e persistência.
- Preservar arquivo inválido e impedir duas sessões na mesma base.

## Pontos a confirmar

- A página 2 diz **no máximo 5 integrantes**. A página 3 diz **mínimo 5 e máximo 6**.
  Confirmem com o professor; o projeto não resolve essa divergência.
- A página 4 cita **23/11** para iteração e **30/11** para apresentação, sem ano.
  Confirmem as datas atuais no AVA.
- Trello aparece como exemplo. Aqui usamos Kanban com GitHub Issues; confirmem
  se a turma exige uma ferramenta específica.
- Registrar tema/equipe na planilha e confirmar que o tema não repete outro grupo.
- Preencher nomes e contribuições reais antes da entrega.
- Envio ao AVA e registro da equipe não foram feitos automaticamente.

## Critérios de aceite

1. Lotar evento e recusar inscrição excedente sem alterar a lista.
2. Recusar inscrição ativa repetida.
3. Cancelar e liberar vaga.
4. Cadastrar sem alterar o arquivo até salvar.
5. Reabrir e recuperar objetos e subclasses.
6. Recusar texto como número e datas impossíveis, mantendo o menu utilizável.
7. Rejeitar base inválida sem sobrescrever o original.
