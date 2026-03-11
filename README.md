# Energy Monitoring Dashboard (IoT + Data Visualization)

## Business Value
Este sistema permite que empresas do setor de energia, fábricas e grandes consumidores industriais:
- **Monitorem** consumo energético em tempo real de múltiplas plantas.
- **Identifiquem** picos de demanda e anomalias de equipamentos.
- **Otimizem** a distribuição energética baseando-se em tendências históricas.
- **Reduzam** desperdícios e custos operacionais através de inteligência de dados.

## Overview
Dashboard profissional para monitoramento de consumo energético em tempo real utilizando dados de séries temporais simulados de medidores IoT. Uma solução de arquitetura distribuída projetada para suportar alta carga de telemetria e Business Intelligence aplicado.

## Technologies

**Frontend**
- Angular / TypeScript
- Chart.js / D3.js (Data Visualization)
- WebSocket (Live Data)

**Backend**
- Java 17 + Spring Boot 3
- Spring Data JPA
- Spring WebSockets
- Spring Boot Actuator (Observability)

**Database**
- PostgreSQL (Time Series Data Focus)

**Infrastructure & DevOps**
- Docker & Docker Compose
- Prometheus & Grafana (Monitoring)
- AWS Ready (ECS, S3, RDS)

## Architecture

![Architecture](docs/images/architecture.png)

```mermaid
graph TD;
    subgraph Edge
        IoT1[IoT Device 1]
        IoT2[IoT Device 2]
    end
    
    subgraph Data Pipeline
        SIM[Data Generator Service \nSpring Scheduled Task]
    end
    
    subgraph Core Backend
        API[Spring Boot REST API & WebSockets]
        ACT[Spring Actuator]
    end
    
    subgraph Data Layer
        DB[(PostgreSQL)]
    end
    
    subgraph Visual Layer
        ANG[Angular Web Dashboard]
        GRAF[Grafana Dashboards]
    end
    
    subgraph Metrics & Logging
        PROM[Prometheus]
    end

    IoT1 -.-> |Telemetry| SIM
    IoT2 -.-> |Telemetry| SIM
    SIM --> API
    API --> |Persist Time Series| DB
    API -- WebSocket Stream --> ANG
    ANG -- REST GET --> API
    API -. Exposes /metrics .-> ACT
    PROM -- Scrapes --> ACT
    GRAF -- Queries --> PROM
```

## Running locally

A infraestrutura completa foi "Dockerizada" para garantir consistência entre ambientes.

1. Clone o repositório
2. Suba o banco de dados e os serviços de monitoramento:
```bash
docker-compose up -d
```
3. Inicie o Backend Spring Boot.
4. Instale as dependências e inicie o Angular:
```bash
cd frontend
npm install
npm start
```

## API examples

`GET /api/consumption/hourly/1`
Retorna o agrupamento horário das séries temporais de consumo.

## Cloud Deployment (AWS / GCP Ready)
- **Frontend App:** AWS S3 + CloudFront (CDN)
- **Backend Service:** AWS ECS (Fargate) / Compute Engine
- **Relational DB:** AWS RDS PostgreSQL Multi-AZ
