# 🏬 Retail Inventory System

## Arquitetura utilizada CQRS

Este projeto implementa um **sistema de gerenciamento de estoque** baseado nos padrões **CQRS (Command Query Responsibility Segregation)** e **Event-Driven Architecture**, utilizando **Spring Boot**, **Kafka** e **JPA**.  

O objetivo é oferecer uma arquitetura escalável e consistente para operações de estoque, separando claramente a **camada de escrita (command)** da **camada de leitura (query)**.  

---

## Proposta de solução para a problemática

- Para resolver o problema será realizado a migração para uma nova estrutura mais robusta e disponível.
- Utilizaremos scripts no AWS Lambda, Cloud Functions ou Azure Functions para desenvolver o gateway que vai processar a carga de dados inicial. 
- O gateway irá consumir os endpoints da nova API construida no padrão CQRS.
- Para cada loja acessar o novo sistema serão disponibilizados usuários de acesso, e todas as lojas acessarão a mesma infraestrutura em núvem.
- A arquitetura utilizada garante a consistencia na escrita e velocidade na consulta.
- Se acaso formos vender a solução o novo sistema para outras lojas concorrentes utilizaremos multitenancia para segmentar as bases.

---

## Por que CQRS?

A arquitetura foi escolhida porque o domínio de **estoque** exige:

- **Separação clara de responsabilidades**  
  - *Command Side* → garante regras de negócio e consistência na escrita.  
  - *Query Side* → otimizado para consultas rápidas e flexíveis.  

- **Escalabilidade independente**  
  É possível escalar leitura e escrita de forma separada conforme a demanda.  

- **Eventos como fonte de verdade**  
  Kafka permite integrar outros serviços, reprocessar histórico e auditar mudanças.  

- **Consistência eventual aceitável**  
  Mudanças aparecem nas consultas após alguns ms/s, o que é adequado para estoque.  

- **Evolução futura facilitada**  
  Novas projeções ou integrações podem ser adicionadas apenas consumindo eventos, sem alterar o fluxo principal.

---


## 🚀 Tecnologias Principais

- **Java 21**
- **Spring Boot 3**
- **Spring Data JPA**
- **Kafka** (mensageria de eventos)
- **Flyway** (migração de banco de dados)
- **H2 / PostgreSQL** (persistência)  REPRESENTANDO DUAS INSTANCIAS DE BANCO RELACIONAL PARA COMMAND E UM BANCO NOSQL PARA QUERY
- **Maven Multi-Module**
  
---

### Decisões de implementação no projeto
- **Kafka** como barramento de eventos (pub/sub, retenção, reprocesso, DLQ).
- **Outbox Pattern** no *Command* para publicar eventos com segurança transacional (grava no DB e registra no outbox no mesmo commit; um *publisher* confiável envia ao Kafka; idempotência no consumidor).
- **Módulos separados:**
  - `retail-command` (REST de comandos, domínio, persistência de escrita, outbox).
  - `retail-query` (consumidores Kafka, *projectors*, *views* otimizadas e REST de leitura).
  - `retail-shared` (contratos de eventos/DTOs).
- **Flyway** para versionar os schemas de `command` e `query` de forma independente.
- **H2/PostgreSQL** conforme ambiente; o modelo do *Query* pode divergir do *Command* sem conflito.

---

## 🌐 Endpoints Principais

### 🔹 Command API (`/api/commands`)
Responsável por operações de escrita (CQRS - Command Side).

#### 📦 Inventory
- **POST** `/api/commands/inventories/restock`  
  Reabastece o estoque de um produto em um warehouse.  

- **POST** `/api/commands/inventories/reserve`  
  Reserva itens do estoque para um pedido.  

- **POST** `/api/commands/inventories/cancel-reservation`  
  Cancela uma reserva de estoque existente.  

- **POST** `/api/commands/inventories/sale`  
  Registra a saída de itens por venda.  

- **POST** `/api/commands/inventories/move`  
  Transfere estoque de um warehouse para outro.  

- **POST** `/api/commands/inventories/thresholds`  
  Define limites mínimos e máximos de estoque (alertas).  

#### 🏬 Warehouse
- **POST** `/api/commands/warehouses`  
  Cria um novo warehouse.  

- **PUT** `/api/commands/warehouses/{id}`  
  Atualiza dados de um warehouse existente.  

- **DELETE** `/api/commands/warehouses/{id}`  
  Remove um warehouse.

#### 🛒 Product
- **POST** `/api/commands/products`  
  Cria um novo produto.  
  _Campos típicos_: `sku`, `name`, `category`, `brand`, `priceAmount`, `priceCurrency`.

- **PUT** `/api/commands/products/{id}`  
  Atualiza os dados de um produto existente.

- **DELETE** `/api/commands/products/{id}`  
  Remove um produto.

---

### 🔹 Query API (`/api/query`)
Responsável por consultas (CQRS - Query Side).

#### 📦 Inventory
- **GET** `/api/query/inventories`  
  Lista estoques (suporta paginação e filtros).  

- **GET** `/api/query/inventories/{id}`  
  Detalha um item de estoque específico.  

#### 🏬 Warehouse
- **GET** `/api/query/warehouses`  
  Lista warehouses cadastrados.  

- **GET** `/api/query/warehouses/{id}`  
  Detalha um warehouse específico.

#### 🛒 Product
- **GET** `/api/query/products`  
  Lista produtos (paginação e filtros por `sku`, `name`, `category`, `brand`).  
  _Query params comuns_: `page`, `size`, `sort`, `sku`, `name`, `category`, `brand`.

- **GET** `/api/query/products/{id}`  
  Detalha um produto específico.

- **GET** `/api/query/products/sku/{sku}`  
  Busca produto pelo SKU (útil para integrações).
