# Atlas

[![CI](https://github.com/MarroneTatibano/Atlas/actions/workflows/ci.yml/badge.svg)](https://github.com/MarroneTatibano/Atlas/actions/workflows/ci.yml)

API REST para controle de estoque, desenvolvida com Java e Spring Boot.

O Atlas permite cadastrar produtos e categorias, registrar entradas e saídas de estoque e consultar o histórico de movimentações de cada produto. O estoque só é alterado por movimentações, garantindo que o histórico sempre explique o saldo atual.

## Funcionalidades

- **Produtos:** cadastro, listagem, busca por id, atualização e exclusão
- **Categorias:** CRUD completo, com nomes únicos (sem diferenciar maiúsculas e minúsculas)
- **Listagem paginada** de produtos, ordenada pelo nome e com filtro por categoria
- **Entrada e saída de estoque**, com bloqueio de saída maior que o estoque disponível
- **Histórico de movimentações** por produto, com tipo, quantidade e data/hora
- **Estoque inicial** do cadastro registrado automaticamente no histórico
- **Alerta de estoque baixo:** cada produto tem um estoque mínimo, e a API indica e lista os produtos abaixo dele
- **Validação** dos dados de entrada, com mensagens de erro por campo
- **Regras de integridade:** uma categoria com produtos vinculados não pode ser excluída
- **Documentação interativa** com Swagger UI

## Tecnologias

- Java 25
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA / Hibernate
- Bean Validation
- PostgreSQL
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, MockMvc e H2 (testes)
- Maven

## Arquitetura

O projeto segue uma arquitetura em camadas:

```
controller   → recebe as requisições HTTP e devolve as respostas
service      → regras de negócio
repository   → acesso ao banco de dados (Spring Data JPA)
model        → entidades JPA (Produto, Categoria, Movimentacao)
dto          → objetos de entrada e saída da API (records)
exception    → tratamento global de erros
config       → configuração da documentação OpenAPI
```

As entidades não são expostas diretamente na API: a entrada e a saída usam DTOs, o que separa o formato da API da estrutura do banco.

## Endpoints

Com a aplicação rodando, a documentação interativa fica em **http://localhost:8080/swagger-ui.html**. Nela é possível ver todas as rotas, os campos de cada requisição e testar a API pelo navegador. A especificação OpenAPI em JSON fica em `http://localhost:8080/v3/api-docs`.

### Produtos

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/produtos` | Lista os produtos de forma paginada (padrão: página 0, 10 itens) |
| `GET` | `/produtos?pagina={n}&tamanho={n}` | Escolhe a página e a quantidade por página (1 a 100) |
| `GET` | `/produtos?categoriaId={id}` | Lista os produtos de uma categoria (também paginado) |
| `GET` | `/produtos/{id}` | Busca um produto |
| `POST` | `/produtos` | Cadastra um produto |
| `PUT` | `/produtos/{id}` | Atualiza nome, preço, estoque mínimo e categoria |
| `DELETE` | `/produtos/{id}` | Exclui um produto e seu histórico |

### Estoque

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/produtos/{id}/entrada` | Registra uma entrada de estoque |
| `POST` | `/produtos/{id}/saida` | Registra uma saída de estoque |
| `GET` | `/produtos/{id}/movimentacoes` | Lista o histórico do produto (mais recentes primeiro) |
| `GET` | `/produtos/estoque-baixo` | Lista os produtos com estoque abaixo do mínimo (menor estoque primeiro) |

### Categorias

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/categorias` | Lista as categorias |
| `GET` | `/categorias/{id}` | Busca uma categoria |
| `POST` | `/categorias` | Cadastra uma categoria |
| `PUT` | `/categorias/{id}` | Atualiza uma categoria |
| `DELETE` | `/categorias/{id}` | Exclui uma categoria sem produtos |

## Exemplos

**Cadastrar um produto**

`POST /produtos`

```json
{
  "nome": "Dipirona 500mg c/10",
  "preco": 3.49,
  "estoque": 20,
  "estoqueMinimo": 10,
  "categoriaId": 1
}
```

O `estoqueMinimo` e o `categoriaId` são opcionais. Sem `estoqueMinimo`, o valor é 0 (sem alerta).

Resposta `201 Created`:

```json
{
  "id": 1,
  "nome": "Dipirona 500mg c/10",
  "preco": 3.49,
  "estoque": 20,
  "estoqueMinimo": 10,
  "estoqueBaixo": false,
  "categoria": { "id": 1, "nome": "Medicamentos" }
}
```

O campo `estoqueBaixo` é `true` quando o estoque está abaixo do mínimo.

**Listar produtos (paginado)**

`GET /produtos?pagina=0&tamanho=2`

Resposta `200 OK`:

```json
{
  "conteudo": [
    { "id": 1, "nome": "Dipirona 500mg c/10", "preco": 3.49, "estoque": 20, "estoqueMinimo": 10, "estoqueBaixo": false, "categoria": { "id": 1, "nome": "Medicamentos" } },
    { "id": 2, "nome": "Sabonete", "preco": 2.50, "estoque": 50, "estoqueMinimo": 0, "estoqueBaixo": false, "categoria": null }
  ],
  "pagina": 0,
  "tamanho": 2,
  "totalElementos": 3,
  "totalPaginas": 2,
  "ultima": false
}
```

**Registrar uma saída**

`POST /produtos/1/saida`

```json
{ "quantidade": 5 }
```

Se a quantidade for maior que o estoque, a resposta é `409 Conflict`:

```json
{ "erro": "Estoque insuficiente. Disponível: 20" }
```

**Erro de validação**

Um `POST /produtos` sem o preço retorna `400 Bad Request`:

```json
{ "preco": "não deve ser nulo" }
```

## Códigos de resposta

| Status | Quando |
|---|---|
| `200 OK` | Consulta, atualização ou movimentação realizada |
| `201 Created` | Produto ou categoria cadastrado |
| `204 No Content` | Exclusão realizada |
| `400 Bad Request` | Dados inválidos, categoria informada inexistente ou paginação inválida |
| `404 Not Found` | Produto ou categoria não encontrado |
| `409 Conflict` | Estoque insuficiente, nome de categoria repetido ou categoria com produtos |

## Como executar

### Pré-requisitos

- Java 25
- PostgreSQL

### Passos

1. Clone o repositório:

   ```bash
   git clone https://github.com/MarroneTatibano/Atlas.git
   cd Atlas
   ```

2. Crie o banco de dados no PostgreSQL:

   ```sql
   CREATE DATABASE atlas_bd;
   ```

3. Defina a senha do banco na variável de ambiente `DB_PASSWORD`:

   ```bash
   # Linux / macOS / Git Bash
   export DB_PASSWORD=sua_senha
   ```

   ```powershell
   # PowerShell
   $env:DB_PASSWORD="sua_senha"
   ```

   O usuário e a URL de conexão estão em `src/main/resources/application.properties` (padrão: usuário `postgres`, banco `atlas_bd` em `localhost:5432`).

4. Execute a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

A API fica disponível em `http://localhost:8080`, e a documentação em `http://localhost:8080/swagger-ui.html`. As tabelas são criadas automaticamente na primeira execução.

## Testes

O projeto tem testes unitários dos services (com Mockito), testes da camada web dos controllers (com `@WebMvcTest` e MockMvc), testes das consultas ao banco (com `@DataJpaTest`) e um teste que sobe a aplicação completa.

Os testes usam o banco em memória **H2**, configurado em `src/test/resources/application.properties`. Por isso não precisam do PostgreSQL nem da variável `DB_PASSWORD`:

```bash
./mvnw test
```

Os testes também rodam automaticamente no GitHub Actions a cada push e pull request para o `master`.
