# JP Capacitação 2026 — Anderson Belucci

API REST de e-commerce desenvolvida como projeto de capacitação, cobrindo o ciclo completo de compras: cadastro de produtos, gerenciamento de estoque, carrinho de compras e fluxo de pedidos.

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| **Java** | 21 | Linguagem de programação |
| **Spring Boot** | 4.0.4 | Framework principal |
| **Spring Web MVC** | — | Criação dos endpoints REST |
| **Spring Data JPA** | — | Persistência e acesso a dados |
| **Spring Validation** | — | Validação de dados de entrada |
| **Hibernate** | — | ORM (mapeamento objeto-relacional) |
| **Oracle Database XE** | — | Banco de dados relacional |
| **ojdbc11** | — | Driver JDBC para Oracle |
| **Springdoc OpenAPI / Swagger UI** | 3.0.2 | Documentação interativa da API |
| **Lombok** | — | Redução de código boilerplate |
| **Maven** | — | Gerenciamento de dependências e build |
| **Spring Boot DevTools** | — | Hot reload em desenvolvimento |

---

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/br/com/indra/jp_capacitacao_2026_anderson_belucci/
│   │   ├── controller/       # Endpoints REST
│   │   ├── service/          # Regras de negócio
│   │   ├── model/            # Entidades JPA e Enums
│   │   ├── repository/       # Acesso a dados (JpaRepository)
│   │   ├── dto/              # Objetos de requisição (Records)
│   │   └── exception/        # Exceções personalizadas e handler global
│   └── resources/
│       └── application.properties
└── test/
    └── java/...
        └── JpCapacitacao2026AndersonBelucciApplicationTests.java
```

---

## 🚀 Como Executar

### Pré-requisitos

- Java 21+
- Maven 3.9+
- Oracle Database XE acessível em `192.168.0.2:1521`

### Executando a aplicação

```bash
./mvnw spring-boot:run
```

A API estará disponível em: `http://localhost:9090`

Documentação Swagger UI: `http://localhost:9090/swagger-ui.html`

---

## 📦 Funcionalidades Implementadas

### 1. Produtos (`/produtos`)

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/produtos` | Lista todos os produtos |
| `GET` | `/produtos/{id}` | Busca produto por ID |
| `POST` | `/produtos` | Cadastra novo produto |
| `PUT` | `/produtos/{id}` | Atualiza nome do produto |
| `DELETE` | `/produtos/{id}` | Remove produto |

### 2. Categorias

Gerenciadas pelo `CategoriaService`. Restrição: não é possível excluir uma categoria que possua produtos vinculados (retorna `409 CONFLICT`).

### 3. Carrinho de Compras (`/carrinhos`)

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/carrinhos` | Cria novo carrinho (`ABERTO`) |
| `GET` | `/carrinhos/{id}` | Consulta carrinho com itens |
| `POST` | `/carrinhos/{id}/itens` | Adiciona item ao carrinho (valida estoque) |
| `DELETE` | `/carrinhos/{carrinhoId}/itens/{itemId}` | Remove item do carrinho |
| `POST` | `/carrinhos/{id}/finalizar` | Finaliza carrinho e registra saída de estoque |

### 4. Pedidos (`/pedidos`)

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/pedidos` | Cria pedido a partir de carrinho finalizado |
| `GET` | `/pedidos` | Lista todos os pedidos |
| `GET` | `/pedidos/{id}` | Consulta pedido por ID |
| `POST` | `/pedidos/{id}/confirmar` | Confirma pagamento (`PENDENTE → CONFIRMADO`) |
| `POST` | `/pedidos/{id}/enviar` | Registra envio (`CONFIRMADO → ENVIADO`) |
| `POST` | `/pedidos/{id}/entregar` | Registra entrega (`ENVIADO → ENTREGUE`) |
| `POST` | `/pedidos/{id}/cancelar` | Cancela pedido e reverte o estoque (`PENDENTE/CONFIRMADO → CANCELADO`) |

### 5. Estoque (`/estoque`)

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/estoque/{produtoId}` | Consulta saldo atual de estoque |
| `POST` | `/estoque/{produtoId}/entrada` | Registra entrada de estoque com motivo |
| `GET` | `/estoque/{produtoId}/transacoes` | Lista histórico de transações (mais recentes primeiro) |

---

## 🗄️ Modelo de Dados

### Entidades principais

- **Produto** — nome, descrição, preço, código de barras, categoria
- **Categoria** — nome e descrição únicos; relacionamento 1:N com Produto
- **Estoque** — quantidade atual por produto (1:1 com Produto)
- **Carrinho** — status (`ABERTO` / `FINALIZADO`), data de criação, lista de itens
- **CarrinhoItem** — produto, quantidade e preço unitário no momento da adição
- **Pedido** — origem do carrinho, status, total, timestamps, snapshot dos itens
- **PedidoItem** — produto, quantidade e preço unitário (snapshot do pedido)
- **InventarioTransicao** — log de auditoria de todas as movimentações de estoque (tipo `ENTRADA`/`SAIDA`, quantidade, data/hora, motivo)

### Enums

| Enum | Valores |
|---|---|
| `StatusCarrinho` | `ABERTO`, `FINALIZADO` |
| `StatusPedido` | `PENDENTE`, `CONFIRMADO`, `ENVIADO`, `ENTREGUE`, `CANCELADO` |
| `TipoTransacao` | `ENTRADA`, `SAIDA` |

---

## 🔄 Fluxo de Negócio

```
[Criar Carrinho] → [Adicionar Itens] → [Finalizar Carrinho]
                                                ↓
                                        [Criar Pedido]
                                                ↓
                                        [Confirmar Pedido]
                                                ↓
                                        [Enviar Pedido]
                                                ↓
                                        [Entregar Pedido]

                           (a qualquer momento antes de ENVIADO)
                                        [Cancelar Pedido] → reverte estoque
```

---

## ⚠️ Tratamento de Erros

Todas as exceções são centralizadas no `GlobalExceptionHandler` (`@RestControllerAdvice`) e retornam respostas JSON no formato:

```json
{ "erro": "mensagem descritiva do erro" }
```

| Exceção | HTTP | Cenário |
|---|---|---|
| `ProdutoNaoEncontradoException` | 404 | Produto não existe |
| `ProdutoNomeInvalidoException` | 400 | Nome do produto vazio ou nulo |
| `CategoriaNaoEncontradaException` | 404 | Categoria não existe |
| `CategoriaComProdutosException` | 409 | Tentativa de excluir categoria com produtos |
| `EstoqueInsuficienteException` | 422 | Estoque insuficiente para a operação |
| `CarrinhoNaoEncontradoException` | 404 | Carrinho não existe |
| `CarrinhoFinalizadoException` | 409 | Tentativa de modificar carrinho finalizado |
| `CarrinhoVazioException` | 400 | Tentativa de criar pedido de carrinho vazio |
| `PedidoNaoEncontradoException` | 404 | Pedido não existe |
| `PedidoTransicaoInvalidaException` | 409 | Transição de status inválida |

---

## ⚙️ Configurações

```properties
server.port=9090

spring.datasource.url=jdbc:oracle:thin:@//192.168.0.2:1521/XE
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
```

> **Nota:** O DDL é gerenciado manualmente (`ddl-auto=none`). As tabelas devem ser criadas previamente no banco Oracle.
