-- Opcional (se não estiver no JDBC URL):
-- SET MODE PostgreSQL;

-- ===========================
-- processed_event
-- ===========================
create table if not exists processed_event (
  id            uuid         primary key,
  topic         varchar(200) not null,
  partition_id  integer      not null,
  offset_value  bigint       not null,
  processed_at  timestamp    not null default current_timestamp,
  constraint uk_evt_topic_partition_offset
    unique (topic, partition_id, offset_value)
);

-- ===========================
-- vw_warehouse
-- ===========================
create table if not exists vw_warehouse (
  id           uuid         primary key,
  name         varchar(200) not null,
  address      varchar(255),
  city         varchar(80),
  state        varchar(80),
  country      varchar(80),
  postal_code  varchar(20),
  phone        varchar(40)
);

create index if not exists idx_vw_wh_city  on vw_warehouse(city);
create index if not exists idx_vw_wh_state on vw_warehouse(state);

-- ===========================
-- vw_product
-- ===========================
create table if not exists vw_product (
  id              uuid          primary key,
  sku             varchar(60)   not null,
  name            varchar(200)  not null,
  description     varchar(1000),
  category        varchar(100),
  brand           varchar(100),
  model           varchar(100),
  ean             varchar(60),
  price_amount    decimal(19,2),
  price_currency  varchar(3)
);

create index if not exists idx_vw_product_sku on vw_product(sku);
create index if not exists idx_vw_product_ean on vw_product(ean);

-- ===========================
-- vw_inventory
-- ===========================
create table if not exists vw_inventory (
  id                     uuid         primary key,
  product_id             uuid         not null,
  product_sku            varchar(60)  not null,
  warehouse_id           uuid         not null,
  quantity_available     integer      not null,
  quantity_reserved      integer      not null,
  quantity_damaged       integer      not null,
  minimum_stock_level    integer,
  maximum_stock_level    integer,
  last_restock_date      timestamp,
  last_sale_date         timestamp,
  lead_time_days         integer,
  location               varchar(60),
  batch_number           varchar(60),
  expiration_date        timestamp,
  status                 varchar(20)  not null,
  constraint uk_vw_inv_prod_wh unique (product_id, warehouse_id),
  constraint ck_vw_inv_status check (status in ('ACTIVE','INACTIVE','BLOCKED','EXPIRED'))
);

create index if not exists idx_vw_inv_sku on vw_inventory(product_sku);
create index if not exists idx_vw_inv_wh  on vw_inventory(warehouse_id);
create index if not exists idx_vw_inv_exp on vw_inventory(expiration_date);

-- ===========================
-- vw_inventory_activity (append-only)
-- ===========================
create table if not exists vw_inventory_activity (
  id               uuid         primary key,
  event_type       varchar(60)  not null,
  product_id       uuid,
  product_sku      varchar(60),
  warehouse_id     uuid,
  delta_available  integer,
  delta_reserved   integer,
  occurred_at      timestamp    not null
);

create index if not exists idx_act_sku_wh on vw_inventory_activity(product_sku, warehouse_id);
