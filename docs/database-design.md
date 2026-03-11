# Database Design & Architecture

Este documento descreve as decisões de arquitetura de banco de dados para suportar a ingestão de telemetria IoT do Dashboard de Monitoramento de Energia.

A base de dados escolhida foi o **PostgreSQL** por sua conformidade ACID e extensibilidade, sendo ideal estruturar modelagens relacionais em conjunto com alto volume de cargas temporais.

## Modelo Relacional

O design de banco de dados gira em torno da separação entre metadados estáticos dos sensores e os crescentes logs temporais (Time Series).

### 1. Tabela: `meter`
Representa as dimensões de negócio e propriedades físicas dos sensores (devices).

| Coluna | Tipo | Descrição |
|--------|------|-----------|
| `id` | SERIAL (PK) | Chave primária autoincremento do medidor |
| `name` | VARCHAR(100) | Identificador humano do medidor (ex: "Medidor Principal") |
| `location` | VARCHAR(100) | Localização física na planta/indústria |
| `created_at`| TIMESTAMP | Data de registro do equipamento no sistema |

### 2. Tabela: `energy_consumption`
Representa os fatos transacionais. É a tabela que modela as séries temporais (Time Series Data).

| Coluna | Tipo | Descrição |
|--------|------|-----------|
| `id` | SERIAL (PK) | Chave primária da medição |
| `meter_id` | INTEGER (FK) | Relacionamento lógico com o medidor (`meter.id`) |
| `consumption_value` | FLOAT8 | Leitura de consumo em kWh |
| `timestamp`| TIMESTAMP | Marcação de tempo exata da leitura na borda |

*Nota sobre Integridade:*
* A FK `meter_id` possui `ON DELETE CASCADE`. Em reestruturações de planta, deletar um medidor eliminará seu histórico.

## Índices de Performance

Como a tabela de consumo armazena logs de **Time Series**, operações analíticas e agregações em *queries ranges* (ex: "Consumo das últimas 24 horas") são constantes.

Implementamos as seguintes otimizações do lado do Banco:

```sql
-- Indexação fundamental para consultas filtrando por sensor:
CREATE INDEX idx_energy_consumption_meter_id ON energy_consumption(meter_id);

-- Indexação B-Tree por timestamps, vital para Agregações Horárias/Diárias:
CREATE INDEX idx_energy_consumption_timestamp ON energy_consumption(timestamp);
```

## Estratégia de Agregação e Processamento

Devido à alta volumetria dos dados da borda (milhares de requisições IoT/minuto), a camada de aplicação Spring processa as agregações lendo ranges de timestamp suportadas pelos índices em:

1. **Hourly Aggregation:** Capturando todas as inserções no `startOfDay` e somando frações horárias.
2. **Daily Aggregation:** `GROUP BY` e `SUM()` diários dos registros indexados.
3. **Monthly Aggregation:** Rolling up dos dados diários por mês.

*Future roadmap:* Conforme os logs ultrapassarem dezenas de milhões de linhas por mês, pode-se avaliar a migração de Time Series puras para extensões como o **TimescaleDB** ou a inserção de *Materialized Views* no Postgres para as agregações do Dashboard.
