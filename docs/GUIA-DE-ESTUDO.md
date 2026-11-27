# Guia do código, passo a passo

Abra o projeto no VS Code com a extensão Java ou na IDE utilizada em aula.
Estude na ordem abaixo. Não tente decorar as dez classes de uma vez.

## 1. Entenda os objetos antes do menu

### Participante

Arquivo: src/br/edu/eventos/modelo/Participante.java.

Representa uma pessoa cadastrada: id, nome e e-mail.
O construtor exige um objeto válido. O id é final porque identifica o cadastro.

~~~java
Participante ana = new Participante(1, "Ana Exemplo", "ana@example.com");
~~~

Participante é a **classe**; ana é uma **referência** para um objeto dessa classe.
Outro participante é outro objeto, embora siga o mesmo modelo.

Os campos private não são acessados diretamente pelo menu. Getters leem;
setters validam antes de alterar. Isso é **encapsulamento**.

O serviço ainda controla regras entre objetos: por exemplo, se outro participante
já usa o e-mail. Um setter sozinho não conhece toda a coleção.

### Evento

Contém id, título, data/hora, capacidade e local. LocalDateTime representa data e hora
do evento sem fuso horário. Aqui todos usam o horário local do computador.

O construtor chama os setters de validação. Capacidade 0 é recusada no modelo.
A decisão de exigir data futura fica no serviço porque depende do momento da operação.

## 2. Veja a herança funcionando

Arquivo: modelo/EventoOnline.java.

~~~java
public class EventoOnline extends Evento
~~~

EventoOnline **é um Evento**. Reutiliza id, título, data e capacidade.
Acrescenta link, chama o construtor da classe base com super(...) e
sobrescreve getDescricaoLocal().

~~~java
Evento evento = new EventoOnline(2, "Palestra", data, 20, "https://exemplo.com/sala");
System.out.println(evento.getDescricaoLocal());
~~~

A referência é do tipo Evento, mas o objeto é EventoOnline. O Java escolhe a versão
sobrescrita em tempo de execução: isso é **polimorfismo**.

Evento.toString() chama getDescricaoLocal(). Por isso a mesma listagem mostra
"Presencial: ..." ou "Online: ..." sem duplicar todo o método de apresentação.

**Exercício:** explique o papel de super, extends e @Override sem olhar o texto.

## 3. Entenda a relação entre evento e pessoa

Arquivo: modelo/Inscricao.java.

Inscricao contém seu próprio id, eventoId, participanteId, criadaEm e ativa.
É a ligação entre os dois cadastros.

Uma pessoa pode estar em vários eventos; um evento pode ter várias pessoas.
Isso é uma relação **muitos para muitos**, representada pela classe Inscricao.

Armazenamos os ids na ligação. Para mostrar nomes/títulos, o serviço busca os objetos
nas listas em memória. Não há consulta ao arquivo.

Cancelar cria uma versão com ativa = false e preserva os outros campos. A inscrição
não é apagada. Uma reinscrição recebe outro id e mantém o histórico anterior.

## 4. Leia DadosSistema

Agrupa três coleções List, implementadas por ArrayList.

- List é o contrato da coleção.
- ArrayList é uma implementação que guarda uma sequência de elementos.
- List<Evento> só aceita objetos compatíveis com Evento, incluindo EventoOnline.

O objeto DadosSistema é o retrato salvo no arquivo. Não representa uma tabela SQL.

Seu construtor de cópia copia as listas, não faz cópia profunda dos objetos.
As consultas públicas do serviço criam novas instâncias dos modelos mutáveis,
evitando que o menu altere o estado interno sem passar pelas regras.

## 5. Concentre-se no serviço

Arquivo: servico/SistemaEventos.java.

É a classe central para a apresentação: conhece os objetos e as regras.

### Rastreie inscrever

1. eventoInterno confirma que o evento existe.
2. participanteInterno confirma que a pessoa existe.
3. exigirDataFutura impede inscrição em evento iniciado.
4. O laço procura inscrição ativa da mesma pessoa no mesmo evento.
5. totalAtivas conta as ocupações; a capacidade é conferida.
6. O programa calcula um id e cria a inscrição.
7. Adiciona o objeto à lista e marca alterado = true.

**Não existe abrir/ler/gravar arquivo nesse fluxo.**

Os ids são calculados pelo maior id ainda presente na coleção + 1.
Não são posições da lista e não têm setter. Um cadastro removido sem histórico pode
permitir reaproveitamento futuro daquele número; o sistema não promete sequência
histórica global. Inscrições nunca são removidas, então seus ids não são reaproveitados.

### Cuidado com a ordem

Todas as verificações precisam ocorrer antes do add. Do contrário, uma operação
recusada poderia deixar a lista modificada.

Editar evento primeiro valida a capacidade e cria o novo objeto. Só depois usa set
na lista para substituir o anterior.

## 6. Interface de persistência

Arquivo: persistencia/RepositorioDados.java.

Define carregar() e salvar(DadosSistema). O serviço depende desse **contrato**.
Ele não precisa conhecer ObjectInputStream ou o caminho físico do arquivo.

RepositorioArquivo é a implementação real. RepositorioEspiao, nos testes,
implementa a mesma interface e conta chamadas. Isso é outro exemplo de polimorfismo.

**Por que ajuda?** É possível testar as regras sem um arquivo real.

## 7. Memória antes de arquivo

Leia MEMORIA-E-ARQUIVO.md. No serviço existem só dois pontos de acesso ao repositório:

- Construtor: carregar.
- Método salvar: salvar.

Os outros métodos usam as coleções de DadosSistema.

Serializable é uma interface marcadora: permite gravar o estado do objeto.
serialVersionUID identifica uma versão serializável da classe.
Não confunda Serializable com RepositorioDados: uma marca compatibilidade com
serialização, a outra define métodos do nosso projeto.

RepositorioArquivo usa try-with-resources para fechar os fluxos, inclusive em erro.
Ao salvar, escreve em um temporário e depois substitui o destino. A tentativa de
movimento atômico depende do sistema de arquivos; existe alternativa sem essa garantia.

O filtro de desserialização limita tipos, profundidade e quantidade de objetos.
É um bônus técnico, não o mecanismo das regras de negócio.
A validação posterior rejeita ids repetidos, vínculos inexistentes e lotação inválida.

## 8. Erros não são todos iguais

RegraNegocioException: pedido recusado por regra, como evento lotado.

IOException: problema de arquivo, como falta de permissão para salvar.

NumberFormatException: texto não pôde virar número.

DateTimeParseException: data/hora inválida, incluindo 31 de fevereiro.

O menu trata esses casos e mostra mensagens. Se salvar falhar durante o uso,
mantém a sessão para tentar de novo. Se falhar na abertura, Aplicacao encerra sem
sobrescrever o original.

## 9. Estude MenuConsole por último

O menu lê linhas completas com Scanner.nextLine(). Isso evita a confusão de misturar
nextInt() com nextLine() e deixar uma quebra de linha pendente.

inteiro() tenta converter e confere o intervalo. dataHora() usa um formato estrito.
Os loops repetem a pergunta quando o formato é inválido.

Os métodos de menu chamam SistemaEventos. Eles não contêm a regra de lotação nem
acessam Files. PrintStream e Scanner são passados ao construtor, permitindo testar
entrada e saída sem alguém digitando.

## 10. Aplicacao junta tudo

1. Interpreta argumentos opcionais.
2. Define a base e obtém uma trava para uma sessão por arquivo.
3. Cria repositório → serviço → menu.
4. Executa o menu.
5. Fecha os recursos.

O modo --demo só semeia uma base vazia. demonstracao.bat usa outro arquivo.
Não inventa um banco de dados e não modifica a base normal.

## 11. equals, hashCode e toString

**toString:** texto legível para depuração/listagem, não formato de persistência.

**equals:** igualdade lógica. Nos modelos com id, duas referências podem representar
o mesmo cadastro. Comparar com == testa se é a mesma referência.

**hashCode:** objetos considerados iguais precisam ter o mesmo hash.
A regra acompanha equals, mesmo sem usar HashMap para guardar os cadastros.

Evento e EventoOnline compartilham a identidade do evento. A subclasse mantém o
mesmo contrato, evitando igualdade assimétrica.

DadosSistema compara suas listas; não é uma comparação profunda de todos os campos
porque o equals dos modelos usa id. Não use essa comparação para detectar edições.

RepositorioArquivo compara caminhos normalizados. Menu, serviço, aplicação e
exceções usam identidade: duas sessões/ocorrências diferentes não viram iguais
só porque estão configuradas do mesmo jeito. Os métodos explícitos atendem ao
pedido literal do PDF sem inventar uma igualdade de domínio para classes técnicas.

## 12. Pontos extras: estude depois do básico

- Filtro de objetos na carga.
- Trava de arquivo.
- Movimento atômico e fallback.
- Referência de método Comparator.comparing(Evento::getDataHora).
- Teste espião e GitHub Actions.

Esses recursos são pequenos complementos. Primeiro domine classe, objeto,
encapsulamento, herança, interface, listas, regras e persistência.

## Exercícios para conferir entendimento

1. Troque a capacidade da oficina de 2 para 3 e preveja o efeito.
2. Acrescente uma validação de limite máximo no nome e crie um teste.
3. Explique por que apagar o laço de duplicidade é um erro.
4. Mostre exatamente quais linhas leem/gravam o arquivo.
5. Sem executar, descreva o resultado de cancelar e reinscrever.
6. Faça uma pequena alteração real em branch e explique o diff ao grupo.
