-- =============================================================
-- Dashboard de Monitoramento de Consumo de Energia
-- Modelo de Dados - schema.sql
-- =============================================================

-- -------------------------------------------------------------
-- Tabela: meter
-- Representa o medidor de energia instalado em um local.
-- -------------------------------------------------------------
CREATE TABLE meter (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    location    VARCHAR(100),
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------------
-- Tabela: energy_consumption
-- Armazena os registros de consumo energético por medidor.
-- -------------------------------------------------------------
CREATE TABLE energy_consumption (
    id                SERIAL PRIMARY KEY,
    meter_id          INTEGER        NOT NULL REFERENCES meter(id) ON DELETE CASCADE,
    consumption_value DOUBLE PRECISION NOT NULL,
    timestamp         TIMESTAMP      NOT NULL
);

-- Índice para acelerar consultas por medidor e período de tempo
CREATE INDEX idx_energy_consumption_meter_id  ON energy_consumption (meter_id);
CREATE INDEX idx_energy_consumption_timestamp ON energy_consumption (timestamp);
