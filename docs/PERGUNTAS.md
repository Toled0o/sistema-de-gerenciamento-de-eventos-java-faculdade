# Perguntas para ensaiar com o professor

Tente responder primeiro sem olhar. Depois compare com a explicação.

| Pergunta | Resposta esperada |
| --- | --- |
| Qual problema vocês resolvem? | Organizar eventos/pessoas/inscrições, evitando duplicidade e excesso de vagas. |
| Qual é a principal regra de negócio? | Não aceitar mais inscrições ativas que a capacidade do evento. |
| Validar e-mail é suficiente como regra do tema? | Não. Também há decisões entre objetos: lotação, duplicidade, cancelamento e histórico. |
| Onde estão as regras? | SistemaEventos. O menu só pede informações e chama o serviço. |
| O cadastro modifica diretamente o arquivo? | Não. Adiciona um objeto à coleção em memória e marca a sessão como alterada. |
| Quando o arquivo é lido? | Uma vez, no construtor do serviço ao iniciar a sessão. |
| Quando é gravado? | Na opção Salvar e na saída normal, por salvar(). |
| Como vocês provam que trabalham em memória? | Repositório espião: 1 carga e 0 gravações depois de várias operações, antes do salvar. |
| O que é classe? | Definição de atributos/comportamentos, como Evento. |
| O que é objeto? | Instância concreta, como a oficina de Java cadastrada. |
| O que é encapsulamento? | Ocultar estado interno e controlar acesso/alterações por métodos. |
| Onde existe herança? | EventoOnline extends Evento. |
| Por que a herança faz sentido? | Um evento online continua sendo um evento e reutiliza suas características comuns. |
| Onde está o polimorfismo? | getDescricaoLocal() sobrescrito; uma referência Evento pode executar o comportamento online. |
| O que faz super? | Acessa o construtor/comportamento da classe base. |
| O que faz @Override? | Indica sobrescrita e permite ao compilador conferir a assinatura. |
| O que é interface? | Contrato de métodos. RepositorioDados tem carregar e salvar. |
| Interface e herança são a mesma coisa? | Não. Herança reutiliza/especializa uma classe; interface define um contrato que implementações atendem. |
| Quais coleções vocês usam? | List com ArrayList para eventos, participantes e inscrições; Set auxiliar valida duplicidades na carga. |
| Por que uma classe Inscricao? | Representa a relação muitos-para-muitos e seus dados, como data e estado. |
| Como o cancelamento libera vaga? | A inscrição vira inativa; totalAtivas deixa de contá-la. |
| Por que não apagar a inscrição? | Para manter o histórico e distinguir uma reinscrição. |
| Por que não excluir evento com inscrição cancelada? | A inscrição histórica ainda precisa apontar para um evento existente. |
| Posso diminuir capacidade de 20 para 5 com 8 inscritos? | Não; o serviço recusa antes de alterar o evento. |
| O que diferencia equals de ==? | equals segue a identidade lógica definida; == compara referência. |
| Por que sobrescrever hashCode? | Para respeitar o contrato: objetos iguais devem ter o mesmo hash. |
| Por que o id é final? | Identidade não deve mudar depois de criar o objeto. |
| Por que a consulta devolve cópias? | Para impedir alteração indireta do estado sem passar pelas regras do serviço. |
| O que é Serializable? | Interface marcadora usada na gravação/recuperação de objetos Java. |
| O que faz serialVersionUID? | Define versão serializável da classe; não migra dados automaticamente. |
| O arquivo é banco de dados? | Não. É um arquivo de objetos serializados da aplicação local. |
| O que ocorre se o arquivo estiver inválido? | A abertura falha com mensagem e preserva o original. |
| Se salvar der erro, vocês perdem a memória? | Não; a sessão continua com alterações pendentes para tentar de novo. |
| Se fechar o terminal à força? | Alterações não salvas podem ser perdidas. |
| Por que usar try-with-resources? | Para fechar recursos também quando acontece exceção. |
| Qual exceção representa lotação? | RegraNegocioException. |
| Onde impedem 31 de fevereiro? | O parser de data/hora estrito do menu. |
| O .lock contradiz a regra de memória? | Não: só coordena uma sessão por base, não guarda nem consulta cadastros. |
| O sistema envia convite ou cria videoconferência? | Não. Link é somente um dado do cadastro online. |
| O que mudariam em uma versão futura? | Filtros, relatório exportável, interface gráfica ou outro repositório, preservando as regras. |

## Desafio de rastreamento

Explique em voz alta, apontando os métodos:

MenuConsole.menuInscricoes → SistemaEventos.inscrever → buscas nas listas →
validações → new Inscricao → add na memória → posteriormente salvar.

Depois encontre no teste o caso que falharia se a verificação de lotação fosse removida.

## Se você não souber uma resposta

Não invente funcionamento que não existe. Abra a classe, encontre o método e
explique o trecho. Treine especialmente os recursos que não foram vistos em aula.
