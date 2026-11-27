# Validação da entrega

## Ambiente local

- Windows x64; JDK Eclipse Temurin 17, preparado sem alterar o Java padrão.
- Compilação com --release 17, UTF-8 e -Xlint:all, sem avisos.
- 49 verificações Java aprovadas.
- JAR testado em processos separados: criar demonstração, sair, reabrir e recuperar dados.
- Segunda sessão na mesma base recusada por trava de arquivo.
- Argumento desconhecido retorna erro de uso.
- Testes usam apenas dados fictícios e diretórios temporários.

## Execução independente no GitHub

Suíte aprovada em Linux, JDK 17, no workflow:
https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/actions/runs/46071427518

## O que o teste de memória garante

O RepositorioEspiao conta uma carga na abertura. Depois de criar, consultar,
editar, inscrever e cancelar, continua com zero gravações. Salvar explicitamente
aumenta o contador para um. Não há arquivo consultado no caminho dessas regras.

## Falhas importantes cobertas

E-mail duplicado, nome/e-mail inválidos, capacidade zero, data passada,
link não HTTPS, evento/pessoa inexistente, inscrição ativa duplicada, lotação,
cancelamento repetido, redução de capacidade inválida, exclusão com histórico,
edição com e-mail repetido, falha de gravação e arquivo corrompido.

A suíte também confere cópias nas consultas, equals/hashCode, preservação da
subclasse online, cancelamento persistido, entrada inválida e fim de entrada.

## Limites da validação

A aprovação dos testes não substitui revisão do grupo nem garante nota.
Ensaio no computador da sala, cadastro da equipe/tema, datas e envio ao AVA
permanecem como tarefas humanas, registradas nas issues.
