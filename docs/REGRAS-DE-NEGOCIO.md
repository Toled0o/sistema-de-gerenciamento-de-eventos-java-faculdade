# Regras de negócio

Uma regra de negócio decide o que o sistema de eventos permite ou impede.
O menu solicita a operação; o serviço decide se ela é permitida.

| Regra | Decisão | Método |
| --- | --- | --- |
| RN01 | Só inscrever pessoa e evento cadastrados | inscrever |
| RN02 | Uma inscrição ativa por pessoa/evento | inscrever |
| RN03 | Não exceder capacidade | inscrever |
| RN04 | Não inscrever em evento iniciado/passado | exigirDataFutura |
| RN05 | Cancelar libera vaga e mantém registro | cancelarInscricao |
| RN06 | Reinscrição após cancelar cria outro registro | inscrever |
| RN07 | Capacidade não fica abaixo das inscrições ativas | editarEvento |
| RN08 | E-mail único sem diferenciar maiúsculas | exigirEmailUnico |
| RN09 | Não excluir pessoa/evento com histórico, nem cancelado | removerEvento/removerParticipante |

## Exemplo para explicar em sala

Uma oficina tem capacidade 2. Ana se inscreve: sobra 1 vaga. Bruno se inscreve:
sobra 0. Carla tenta entrar: o sistema recusa. Ana cancela: volta 1 vaga.
Carla agora pode se inscrever. O cancelamento de Ana continua no histórico.

A contagem percorre a lista de inscrições **na memória** e só considera as ativas.

## Decisões do escopo

Cadastrar/editar evento exige data futura. Eventos carregados podem estar no
passado e continuam consultáveis. Cancelamento após a data é permitido como
correção administrativa; não há política de reembolso.

O tipo do evento é fixado no cadastro. A edição preserva presencial/online.

E-mail usa validação básica de formato, não verifica existência da caixa postal.
Link é HTTPS válido sintaticamente; o sistema não cria nem visita reuniões.

## Evitar alterações parciais

Inscrever verifica existência, data, duplicidade e capacidade **antes** de adicionar
o objeto. Editar cria um novo objeto válido antes de substituir o anterior.
Uma operação recusada não ocupa vaga nem altera a capacidade anterior.
