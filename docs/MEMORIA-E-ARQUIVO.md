# Memória e arquivo

## Conceito central

**RAM:** objetos e listas usados nesta execução, temporários.  
**Arquivo:** uma cópia persistente dos objetos, que permanece após fechar.

~~~mermaid
flowchart LR
  A["Arquivo .dat"] -->|"1. Carga única"| B["Listas na memória"]
  C["MenuConsole"] --> D["SistemaEventos"]
  D -->|"2. Consulta/altera objetos"| B
  B -->|"3. Salvar: menu 4 ou 0"| E["RepositorioArquivo"]
  E --> A
~~~

## 1. Ao iniciar

Aplicacao cria o repositório e o passa ao serviço. No construtor de SistemaEventos:

~~~java
dados = repositorio.carregar();
~~~

Esse é o único carregamento da sessão.

## 2. Ao trabalhar

O cadastro de participante usa:

~~~java
dados.getParticipantes().add(novo);
alterado = true;
~~~

Não abre arquivo. Consultas e regras também percorrem as coleções em memória.
Nenhum método de cadastro/edição/inscrição chama carregar() ou salvar().

## 3. Ao salvar ou sair

Somente o método salvar() do serviço chama:

~~~java
repositorio.salvar(dados);
alterado = false;
~~~

A serialização transforma objetos em bytes. A interface e as regras não precisam
saber o formato do arquivo.

## Como provar

Execute testar.bat e abra testarRegrasEMemoria em TesteSistema.java.
O RepositorioEspiao conta chamadas. Após operações: **1 carga, 0 gravações**.
Após salvar(): **1 gravação**.

O teste real de persistência também verifica que o arquivo ainda não existe
depois dos cadastros e antes de salvar.

## Perguntas comuns

**Se apagar o arquivo com o sistema aberto?** Os objetos já estão na memória;
as consultas não dependem do arquivo. Um salvamento posterior tentará gravá-los.
Não faça isso como rotina.

**Se salvar falhar?** O menu mostra o erro e continua; as alterações permanecem
na memória e a sessão continua marcada como alterada.

**Se faltar energia ou fechar à força?** Mudanças não salvas podem ser perdidas.
Use Salvar durante o trabalho e Salvar e sair no final.

**Por que existe .lock?** É apenas uma trava para impedir sessões concorrentes
na mesma base. Não contém nem consulta cadastros. Não contraria o trabalho em memória.

**Por que binário?** O requisito pede objetos em arquivo. A serialização Java
preserva o grafo de objetos e o tipo EventoOnline. Não é um banco de dados.

## Limitações

O formato depende das classes e do serialVersionUID. Alterações incompatíveis
podem impedir a carga. Não há migração automática ou edição manual do binário.
Um arquivo inválido é preservado e a abertura falha com mensagem.
