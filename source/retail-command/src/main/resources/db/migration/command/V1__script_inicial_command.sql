-- =========================
-- V1__init_command.sql
-- Banco: H2 (file)
-- =========================

-- ======= PRODUCT =======
CREATE TABLE IF NOT EXISTS product (
  id           UUID         PRIMARY KEY,
  sku          VARCHAR(64)  NOT NULL UNIQUE,
  name         VARCHAR(200) NOT NULL,
  description  VARCHAR(1000),
  category     VARCHAR(100),

  price        DECIMAL(19,2) CHECK (price IS NULL OR price >= 0),

  brand        VARCHAR(100),
  model        VARCHAR(100),

  ean          VARCHAR(13),      -- VO Ean (8 ou 13 dígitos)
  CONSTRAINT chk_product_sku_not_blank CHECK (TRIM(sku) <> ''),
  CONSTRAINT chk_product_ean_len CHECK (ean IS NULL OR LENGTH(ean) IN (8, 13))
);

CREATE INDEX IF NOT EXISTS idx_product_sku ON product(sku);
CREATE INDEX IF NOT EXISTS idx_product_ean ON product(ean);

-- ======= WAREHOUSE =======
CREATE TABLE IF NOT EXISTS warehouse (
  id                    UUID         PRIMARY KEY,
  name                  VARCHAR(200) NOT NULL,

  -- Address (VO @Embeddable simplificado)
  address_street        VARCHAR(200),
  address_city          VARCHAR(100) NOT NULL,
  address_state         VARCHAR(100),
  address_country       VARCHAR(100) NOT NULL,
  address_postal_code   VARCHAR(32),

  -- PhoneNumber (VO string único, normalizado)
  phone                 VARCHAR(20)
);

CREATE INDEX IF NOT EXISTS idx_warehouse_city  ON warehouse(address_city);
CREATE INDEX IF NOT EXISTS idx_warehouse_state ON warehouse(address_state);

-- ======= INVENTORY =======
CREATE TABLE IF NOT EXISTS inventory (
  id                   UUID        PRIMARY KEY,
  product_id           UUID        NOT NULL,
  warehouse_id         UUID        NOT NULL,

  quantity_available   INT         NOT NULL CHECK (quantity_available >= 0),
  quantity_reserved    INT         NOT NULL CHECK (quantity_reserved  >= 0),
  quantity_damaged     INT         NOT NULL CHECK (quantity_damaged   >= 0),
  minimum_stock_level  INT         NOT NULL CHECK (minimum_stock_level >= 0),
  maximum_stock_level  INT         NOT NULL CHECK (maximum_stock_level >= 0
                                                   AND maximum_stock_level >= minimum_stock_level),

  last_restock_date    TIMESTAMP,
  last_sale_date       TIMESTAMP,
  lead_time_days       INT         CHECK (lead_time_days IS NULL OR lead_time_days >= 0),

  location             VARCHAR(100),
  batch_number         VARCHAR(100),
  expiration_date      TIMESTAMP,

  status               VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',

  CONSTRAINT fk_inv_product    FOREIGN KEY (product_id)   REFERENCES product(id),
  CONSTRAINT fk_inv_warehouse  FOREIGN KEY (warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT uk_inventory_prod_wh UNIQUE (product_id, warehouse_id),

  CONSTRAINT chk_location_not_blank CHECK (location IS NULL OR TRIM(location) <> ''),
  CONSTRAINT chk_batch_not_blank    CHECK (batch_number IS NULL OR TRIM(batch_number) <> '')
);

CREATE INDEX IF NOT EXISTS idx_inventory_product   ON inventory(product_id);
CREATE INDEX IF NOT EXISTS idx_inventory_warehouse ON inventory(warehouse_id);
CREATE INDEX IF NOT EXISTS idx_inventory_status    ON inventory(status);
