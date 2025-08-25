# 🧠 Integração de IA no Retail Inventory System

## COMO FERRAMENTA DE SUPORTE PESQUISA E CONSULTA FOI UTILIZADO O CHATGPT NO MODELO VERSÃO 5

Este módulo documenta como a Inteligência Artificial foi utilizada no **Retail Inventory System**, um sistema de gerenciamento de estoque baseado em **CQRS** (Command Query Responsibility Segregation) e arquitetura **Event-Driven**.

## 🎯 Objetivo da IA
A IA foi integrada ao projeto com os seguintes propósitos:
- **Auxílio no design de arquitetura:** geração de diagramas, esboços de pacotes e estratégias de separação de responsabilidades.
- **Geração de código boilerplate:** criação de classes de eventos, DTOs, mapeadores e repositórios seguindo os padrões definidos.
- **Automação de testes:** sugestão de cenários de testes unitários e mocks para serviços, controladores e camadas de aplicação.
- **Documentação e suporte:** geração de documentação técnica (`README.md`, `RUN.md`, diagramas explicativos e coleções de API).
- **Refinamento de padrões de design:** apoio na aplicação de **DDD**, **SOLID** e práticas de **Hexagonal Architecture**.

## 🏗️ Exemplos práticos
- **Infraestrutura:** geração de configurações para Kafka, H2/Postgres, Docker Compose e Flyway.
- **Testes unitários:** criação de testes automatizados para mappers, controllers e services, cobrindo casos de sucesso e falha.
- **Swagger/OpenAPI:** documentação dos endpoints de `command` e `query`, com exemplos de `pageable` simplificados.

## 🤖 Benefícios
- Redução do tempo de desenvolvimento em tarefas repetitivas.
- Maior consistência no padrão de código e documentação.
- Apoio em decisões arquiteturais complexas.
- Aceleração na entrega de protótipos e provas de conceito.

## Exemplos de Prompt

```bash
DADA A SEGUINTE ESTRUTURA HUMANAMENTE MONTADA


@Service
@RequiredArgsConstructor
public class WarehouseCommandController {
	...
}


@Service
@RequiredArgsConstructor
public class WarehouseApplicationServiceImpl implements WarehouseApplicationService {
	...

}


@Service
@RequiredArgsConstructor
public class CreateWarehouseUseCaseImpl extends BaseCommand implements CreateWarehouseUseCase {
	...
}


FAÇA O MESMO PARA AS ENTIDADES DE INVENTORY ONDE


public class InventoryEntity {
    @Id
    private UUID id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="product_id")
    private ProductEntity product;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="warehouse_id")
    private WarehouseEntity warehouse;

    private int quantityAvailable;
    private int quantityReserved;
    private int quantityDamaged;
    private int minimumStockLevel;
    private int maximumStockLevel;
    private LocalDateTime lastRestockDate;
    private LocalDateTime lastSaleDate;
    private Integer leadTimeDays;
    private String location;
    private String batchNumber;
    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;
}

AS OPERAÇÔES QUE QUERO SÃO

AdjustDamageCommand
CancelReservationCommand
MoveStockCommand
RegisterSaleCommand
ReserveInventoryCommand
RestockInventoryCommand
SetThresholdsCommand

SIGA COMO EXEMPLO AS REGRAS MONTADAS


@Service
@RequiredArgsConstructor
public class InventoryCommandHandler {


    @Transactional
    public void handle(RestockInventoryCommand cmd) {
	...
    }


    @Transactional
    public void handle(ReserveInventoryCommand cmd) {

	...
    }


    @Transactional
    public void handle(CancelReservationCommand cmd) {
	...
    }


    @Transactional
    public void handle(RegisterSaleCommand cmd) {
	...
    }

    @Transactional
    public void handle(AdjustDamageCommand cmd) {

    }


    @Transactional
    public void handle(SetThresholdsCommand cmd) {
	...
    }


    @Transactional
    public void handle(MoveStockCommand cmd) {
	...
    }
}

```



## Geração de scripts banco de dados

```bash
DADAS AS ENTIDADES

Crie para mim scripts de banco para criar as tabelas


@Data
@Entity
@Table(name = "inventory")
public class InventoryEntity {
    @Id
    private UUID id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="product_id")
    private ProductEntity product;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="warehouse_id")
    private WarehouseEntity warehouse;

    private int quantityAvailable;
    private int quantityReserved;
    private int quantityDamaged;
    private int minimumStockLevel;
    private int maximumStockLevel;
    private LocalDateTime lastRestockDate;
    private LocalDateTime lastSaleDate;
    private Integer leadTimeDays;
    private String location;
    private String batchNumber;
    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;
}


@Data
@Entity
@Builder
@Table(name = "product")
public class ProductEntity {
    @Id
    private UUID id;
    Sku sku;
    String name;
    String description;
    String category;
    Price price;
    String brand;
    String model;
    Ean ean;
}

@Data
@Entity
@Builder
@Table(name = "warehouse")
public class WarehouseEntity {
    @Id
    private UUID id;

    @Column(nullable=false)
    private String name;

    private Address address;
    private PhoneNumber phone;
}


Onde os VOs são Embadded aproveite e anote os vos embadded
```

```bash
Dado os controllers e os commands crie para mim por favor as CURL para postman


@RestController
@RequestMapping("/api/commands/inventories")
@RequiredArgsConstructor
public class InventoryCommandController {
	...
}

@RestController
@RequestMapping("/api/commands/products")
@RequiredArgsConstructor
public class ProductCommandController {
	...
}

```
