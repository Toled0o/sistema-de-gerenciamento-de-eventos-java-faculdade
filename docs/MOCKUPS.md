# Mockups de terminal

A interface escolhida é de terminal porque o PDF exige menu, não interface gráfica.
Estes mockups mostram conteúdo e navegação. A saída real pode variar com os cadastros.

![Mockup de terminal](../assets/mockup.svg)

## Tela principal

~~~text
=== SISTEMA DE EVENTOS E INSCRIÇÕES ===
1 - Eventos
2 - Participantes
3 - Inscrições e relatório
4 - Salvar
0 - Salvar e sair
[Há alterações apenas na memória]
Opção: _
~~~

## Eventos

~~~text
EVENTOS: 1 Listar | 2 Cadastrar | 3 Editar | 4 Remover | 5 Buscar | 0 Voltar
Opção: 2
Tipo: 1 Presencial | 2 Online: 1
Título: Oficina Java
Data e hora (dd/MM/aaaa HH:mm): [data futura]
Capacidade (1 a 10000): 2
Local: Laboratório 2
Criado na memória: 1 | Oficina Java | ...
~~~

## Participantes

~~~text
PARTICIPANTES: 1 Listar | 2 Cadastrar | 3 Editar | 4 Remover | 0 Voltar
Opção: 2
Nome: Ana Exemplo
E-mail: ana@example.com
Criado na memória: 1 | Ana Exemplo | ana@example.com
~~~

## Inscrição e erro de negócio

~~~text
INSCRIÇÕES: 1 Inscrever | 2 Listar histórico | 3 Cancelar | 4 Relatório do evento | 0 Voltar
Opção: 1
Id do evento: 1
Id do participante: 3
Não foi possível: Evento lotado. Nenhuma inscrição foi criada.
~~~

## Cancelamento e relatório

~~~text
Opção: 3
Id da inscrição: 1
Confirma? Digite S para confirmar: S
Cancelada. A vaga foi liberada na memória.

RELATÓRIO: 1 | Oficina Java | ... | capacidade: 2
Ativas: 1 | Vagas: 1
 - 2 | Bruno Exemplo | bruno@example.com
~~~

## Fluxo

Principal → submenu → operação → mensagem → principal.  
Cancelar confirmação com qualquer resposta diferente de S não altera os dados.  
Opção 4 salva e continua; opção 0 salva e sai.
