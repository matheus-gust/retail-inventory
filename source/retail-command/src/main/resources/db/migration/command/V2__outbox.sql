-- =========================
-- V2__add_outbox.sql  (H2 2.x)
-- =========================

CREATE TABLE IF NOT EXISTS outbox (
  id            UUID PRIMARY KEY,                -- @Id @GeneratedValue (Hibernate gera)
  topic         VARCHAR(200),
  event_key     VARCHAR(200),
  payload_json  CLOB,                            -- @Lob
  event_type    VARCHAR(100),

  occurred_at   TIMESTAMP,                       -- java.time.Instant
  published     BOOLEAN NOT NULL DEFAULT FALSE,
  published_at  TIMESTAMP,

  attempts      INT NOT NULL DEFAULT 0,
  last_error    VARCHAR(1000),

  claimed_by    VARCHAR(100),
  claimed_at    TIMESTAMP
);

-- Índices úteis para o worker de publicação/claim
CREATE INDEX IF NOT EXISTS idx_outbox_published_occurred ON outbox(published, occurred_at);
CREATE INDEX IF NOT EXISTS idx_outbox_claimed_by        ON outbox(claimed_by, claimed_at);
CREATE INDEX IF NOT EXISTS idx_outbox_topic_key         ON outbox(topic, event_key);

-- Sanidade
ALTER TABLE outbox ADD CONSTRAINT chk_outbox_attempts_nonneg CHECK (attempts >= 0);