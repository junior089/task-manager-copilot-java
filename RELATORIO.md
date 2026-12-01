# Relatório da atividade

## Integrantes
- Carlos Alberto Soares de Oliveira Junior

## Entrega
- Repositório: https://github.com/junior089/task-manager-copilot-java
- Branch: `aluno/carlos-alberto`
- Pull Request: https://github.com/junior089/task-manager-copilot-java/pull/1

## Prompts utilizados
1. Contexto:
   `Leia AGENTS.md e .github/copilot-instructions.md. Não altere arquivos. Explique a arquitetura do projeto, as regras de domínio e quando cada Skill deve ser usada.`
2. Exploração do backend:
   `Use as regras de AGENTS.md e a Skill backend-java. Não altere arquivos. Explique o fluxo completo de POST /api/tasks, do JSON recebido até a gravação no H2, citando as classes envolvidas.`
3. Planejamento da prioridade:
   `Leia AGENTS.md e use backend-java, frontend e testing quando aplicável. Novo requisito: toda tarefa deve possuir prioridade LOW, MEDIUM ou HIGH. Não implemente ainda. Analise impactos em entidade, DTOs, serviço, API, frontend, validação e testes. Apresente um plano incremental e os arquivos afetados.`
4. Implementação:
   `Implemente o plano em pequenas etapas. Preserve a arquitetura. Ao final de cada etapa, compile ou execute os testes relevantes. Não adicione frameworks nem dependências desnecessárias.`
5. Testes:
   `Use a Skill testing. Revise TaskServiceTest e crie testes para a prioridade. Use Arrange, Act, Assert. Não enfraqueça asserções existentes. Execute mvn test e explique eventuais falhas.`
6. Depuração:
   `A listagem deixou de funcionar. Não altere nada ainda. Investigue frontend e backend, identifique causa raiz, apresente evidência e proponha a menor correção. Aguarde minha autorização para editar.`
7. Code review:
   `Use a Skill code-review. Analise somente o git diff atual e não edite arquivos. Classifique achados em CRITICAL, HIGH, MEDIUM, LOW ou SUGGESTION. Para cada achado, mostre arquivo, evidência, impacto e correção recomendada. Verifique aderência ao AGENTS.md e testes faltantes.`
8. Desafio final:
   `Leia AGENTS.md e use backend-java, frontend e testing. Novo requisito: busca por título (ignorando maiúsculas/minúsculas) e filtro por status em GET /api/tasks?title=...&status=..., podendo ser usados separadamente. Não implemente ainda. Apresente um plano incremental e os arquivos afetados.`

## Plano proposto pelo Copilot
Prioridade:
1. Criar o enum `TaskPriority` (LOW, MEDIUM, HIGH).
2. Adicionar `priority` em `Task` (coluna obrigatória), no construtor e em `update`.
3. Adicionar `@NotNull TaskPriority priority` em `TaskRequest` e o campo em `TaskResponse`.
4. Repassar a prioridade em `TaskService` (create, update e conversão para DTO).
5. Frontend: select de prioridade no formulário, badge na listagem e preenchimento na edição.
6. Testes: ajustar os existentes e criar testes de criação e atualização da prioridade.

Busca e filtro:
1. `TaskRepository`: consultas derivadas `findByTitleContainingIgnoreCase`, `findByStatus` e `findByTitleContainingIgnoreCaseAndStatus`.
2. `TaskService.findAll(title, status)`: escolhe a consulta conforme os filtros informados; título vazio é ignorado.
3. `TaskController`: `@RequestParam(required=false)` para `title` e `status`, delegando ao Service.
4. Frontend: campo de busca, select de status, botões Filtrar e Limpar, mensagem quando não há resultados.
5. Testes cobrindo as combinações dos filtros.

## Alterações aceitas e rejeitadas
Aceitas:
- Enum separado `TaskPriority`, seguindo o padrão de `TaskStatus`.
- Prioridade obrigatória na API (`@NotNull`), com MEDIUM pré-selecionado no frontend.
- Regra de prioridade registrada no `AGENTS.md`.
- Filtros com consultas derivadas do Spring Data, mantendo Controller -> Service -> Repository.
- Handler para `MethodArgumentTypeMismatchException`, para que `status` inválido retorne 400 em JSON no mesmo formato `ApiError`.

Rejeitadas:
- Valor padrão de prioridade no backend: a regra pede prioridade obrigatória, então o backend continua sendo a autoridade e rejeita requisições sem ela.
- Uso de `Specification`/Criteria API para os filtros: mais complexo do que o necessário para dois filtros.
- Filtro feito no frontend: a busca precisa funcionar pela API (`GET /api/tasks?title=...&status=...`).
- Novas dependências ou bibliotecas no frontend: desnecessárias.

## Evidências de testes
`mvn test`:
```text
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
Testes em `TaskServiceTest`:
- `shouldCreateTaskWhenInputIsValid`
- `shouldThrowWhenTaskDoesNotExist`
- `shouldDeleteExistingTask`
- `shouldUpdateExistingTask`
- `shouldSavePriorityWhenCreatingTask`
- `shouldChangePriorityWhenUpdatingTask`
- `shouldFilterByTitleAndStatusWhenBothAreInformed`
- `shouldFilterOnlyByTitleWhenStatusIsNotInformed`
- `shouldFilterOnlyByStatusWhenTitleIsBlank`
- `shouldReturnAllTasksWhenNoFilterIsInformed`
- `shouldTrimTitleBeforeSearching`

Testes manuais da API:
- `POST /api/tasks` válido com `priority` -> 201.
- `POST /api/tasks` com título "ab" e sem `priority` -> 400 com `errors.title` e `errors.priority`.
- `GET /api/tasks/99` -> 404 em JSON.
- `GET /api/tasks?title=copilot&status=PENDING` -> apenas "Estudar Copilot".
- `GET /api/tasks?title=COPILOT` -> "Estudar Copilot" e "Revisar Copilot" (ignora maiúsculas/minúsculas).
- `GET /api/tasks?status=PENDING` -> apenas tarefas pendentes.
- `GET /api/tasks?status=FOO` -> 400 com `"message":"Parâmetro inválido"`.

Frontend testado no navegador: criar, listar, editar (status e prioridade), excluir com confirmação, filtrar por título, por status, pelos dois juntos e limpar filtros.

## Erro investigado e causa raiz
- Erro proposital: em `app.js`, `const api='/api/tasks'` foi alterado para `'/api/task'`.
- Sintoma: a listagem ficou vazia e apareceu a mensagem "Falha na operação".
- Evidência: o console do navegador mostrou `Failed to load resource: the server responded with a status of 404` para `GET /api/task`; `curl -i http://localhost:8095/api/task` também retornou 404 (a aplicação rodou na porta 8095 com `--server.port=8095` porque a 8080 já estava ocupada na máquina), enquanto `/api/tasks` retornava 200.
- Causa raiz: o `TaskController` está mapeado em `@RequestMapping("/api/tasks")`, mas o frontend chamava `/api/task`. O backend estava correto.
- Menor correção: voltar a constante para `'/api/tasks'` (`git checkout -- src/main/resources/static/app.js`). O erro não foi commitado.

## Resultado do code review
- Nenhum achado CRITICAL ou HIGH.
- Arquitetura: `TaskController` só chama `TaskService`; nenhum Controller acessa Repository. DTOs e injeção por construtor preservados.
- MEDIUM (corrigido): `GET /api/tasks?status=FOO` retornava 400 no formato padrão do Spring, diferente do `ApiError`. Evidência: `GlobalExceptionHandler` não tratava `MethodArgumentTypeMismatchException`. Correção: handler que retorna 400 com `ApiError`.
- LOW: o exemplo de `curl` do Passo 6 do README não envia `priority` e agora recebe 400. Impacto: apenas documentação. Correção recomendada: incluir `"priority":"MEDIUM"` no exemplo.
- LOW: não há teste de Controller (`@WebMvcTest`) para os parâmetros `title` e `status`. Impacto: o mapeamento HTTP foi validado apenas manualmente. Correção recomendada: adicionar teste com MockMvc.
- SUGGESTION: ordenar a listagem (por exemplo, por prioridade) em uma próxima versão.
- Segurança: sem segredos no código; stack traces continuam desativados (`server.error.include-stacktrace=never`).

## Aprendizados
- O `AGENTS.md` e as Skills dão contexto fixo ao agente e evitam sugestões fora da arquitetura combinada.
- Pedir primeiro análise e plano, sem editar, facilita revisar o impacto antes de mudar o código.
- Implementar em etapas pequenas e rodar `mvn test` a cada etapa mostra cedo o que quebrou (por exemplo, os testes antigos ao mudar o construtor de `Task`).
- Na depuração, separar diagnóstico de correção leva à causa raiz em vez de mudanças aleatórias.
- O code review sobre o `git diff` encontrou um detalhe de padronização de erro que os testes não pegavam.
- A responsabilidade pelo resultado continua sendo minha: todo diff foi lido antes do commit.
