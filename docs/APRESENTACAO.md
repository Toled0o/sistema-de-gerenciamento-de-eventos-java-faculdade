# Roteiro de apresentação

Proposta de 8 a 10 minutos. Ajustem ao tempo informado pelo professor e preencham
quem apresenta cada parte em EQUIPE.md. Não é necessário decorar o texto.

## 1. Problema — 1 minuto

"Nosso sistema organiza eventos, participantes e inscrições. O foco é impedir
duplicidade e excesso de vagas, preservando o histórico e os dados entre execuções."

Mostre o README e a lista de funcionalidades. Diga que a aplicação é Java local,
com menu de terminal, e que o objetivo é demonstrar OO e regras de negócio.

## 2. Modelos e UML — 2 minutos

Mostre Evento, EventoOnline, Participante e Inscricao.

- EventoOnline herda Evento.
- Inscricao liga pessoa e evento.
- DadosSistema contém as coleções.
- Serviço concentra regras; persistência só carrega/salva.

Mostre getDescricaoLocal e explique o polimorfismo.

## 3. A exigência de memória — 1 minuto

"Na abertura, carregamos o arquivo uma vez. Durante a sessão, todas as consultas
e alterações acontecem nas listas em memória. Só gravamos ao salvar ou sair."

Aponte o construtor e salvar() do serviço. Mostre o teste espião.

## 4. Demonstração — 3 minutos

Use demonstracao.bat. Na primeira execução a oficina tem capacidade 2, Ana já está
inscrita e Bruno/Carla estão cadastrados.

Antes do ensaio, use uma base de demonstração nova. Se a base anterior já tiver sido
alterada, escolha um arquivo novo por --dados com --demo. Não apague a base normal.

### Sequência de opções para uma base demo recém-criada

| Passo | Digitação | Resultado |
| --- | --- | --- |
| Listar eventos | 1, depois 1 | Oficina id 1, capacidade 2, uma vaga |
| Listar pessoas | 2, depois 1 | Ana 1, Bruno 2, Carla 3 |
| Inscrever Bruno | 3, 1, evento 1, pessoa 2 | Inscrição id 2; oficina lotada |
| Repetir Bruno | 3, 1, evento 1, pessoa 2 | Duplicidade recusada |
| Tentar Carla | 3, 1, evento 1, pessoa 3 | Lotação recusada |
| Cancelar Ana | 3, 3, inscrição 1, S | Uma vaga liberada |
| Inscrever Carla | 3, 1, evento 1, pessoa 3 | Inscrição criada |
| Relatório | 3, 4, evento 1 | Bruno e Carla ativos |
| Histórico | 3, 2 | Ana continua como cancelada |
| Salvar e sair | 0 | Arquivo atualizado |
| Reabrir demo | demonstracao.bat | Mesmo estado recuperado |

Na tela principal, cada submenu retorna automaticamente depois de uma operação.
As vírgulas na tabela representam linhas separadas, não devem ser digitadas.

Para mostrar validação, informe uma letra no lugar de um número. Para mostrar
data real, tente cadastrar com 31/02 e corrija para uma data futura.

## 5. Testes e encerramento — 1 minuto

Execute testar.bat, mostre as verificações e a mensagem final.
Destaque os testes de memória, lotação e reabertura do arquivo.

"Separamos interface, regras e persistência. Uma melhoria futura pode trocar a
interface, mantendo as regras. Nesta versão não há pagamento, autenticação ou site."

## Preparação antes de ir para a sala

- Instalar/verificar JDK 17 e executar no computador usado na apresentação.
- Baixar o repositório e guardar um ZIP offline.
- Ensaiar com uma base demo nova e dados fictícios.
- Conferir se o terminal usa UTF-8.
- Confirmar se todos os membros conseguem explicar o fluxo completo.
- Preencher nomes, contribuições e tarefas reais.
- Conferir tema registrado, datas e formato da entrega no AVA.
- Não depender de internet para a demonstração.
