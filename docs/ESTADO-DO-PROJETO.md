# Estado do projeto

## Entrega implementada

Projeto Java independente em D:\TrabalhoEventosInscricoes.
Repositório público: https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade
Versão 1.0.0 publicada com ZIP, JAR, relatório PDF, guia PDF e checksums.

10 classes e uma interface; modelo, serviço, persistência e menu separados.
Carga única na abertura; nenhuma leitura/gravação de cadastros durante regras.
Salvar explícito/final. Teste espião garante 1 carga e 0 gravações nas operações.

## Validação

49 verificações Java aprovadas no Windows e no GitHub Actions com JDK 17.
JAR testado em processos reais: demonstração, reabertura, recuperação e exclusão
mútua de sessões. Lançador PowerShell -Demo testado até saída normal.
Links relativos e presença de comentários/toString/equals/hashCode conferidos.
Relatório PDF: 13 páginas; guia de estudo PDF: 10 páginas.

Workflow aprovado: https://github.com/Toled0o/sistema-de-gerenciamento-de-eventos-java-faculdade/actions/runs/46071986473

## Histórico publicado

- 0d22d90: aplicação, regras em memória, scripts e testes.
- bf17592: requisitos, UML, mockups, estudo e CI.
- 3473b02: Kanban, relatório, guia PDF e validação.

## Pendências do grupo

Issues 5, 6 e 7: revisão/estudo, nomes e contribuições reais, confirmação das
orientações divergentes sobre número de membros, tema registrado e datas,
ensaio e envio ao AVA. Não foram simuladas contribuições dos colegas.

## Próximo comando seguro

git status --short
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/testar.ps1

Para apresentar: demonstracao.bat. A base de demonstração é separada da normal.
Não versionar dados/.dat nem modificar o projeto de buffet por consequência.
