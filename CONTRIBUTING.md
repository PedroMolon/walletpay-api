# Como contribuir

## Fluxo de trabalho

1. Cada tarefa tem uma issue (`WP-xx`).
2. Crie uma branch a partir da `main` atualizada, uma por issue: `feat/wp-17-deposito`, `fix/wp-19-deadlock`, `docs/wp-33-readme`.
3. Faça commits pequenos no padrão Conventional Commits.
4. Abra um Pull Request para a `main` com o título `WP-17 Depósito` e `Closes #<número>` na descrição.
5. Faça o merge com squash e apague a branch.

## Padrão de commits

- `feat:` nova funcionalidade
- `fix:` correção de bug
- `docs:` documentação
- `test:` testes
- `chore:` configuração e tarefas de manutenção
- `refactor:` mudança de código sem alterar comportamento

Exemplo: `feat: adiciona depósito na carteira`

## Rodando o projeto

1. `cp .env.example .env`
2. `docker compose up -d`
3. `./mvnw spring-boot:run`

## Testes

`./mvnw verify`