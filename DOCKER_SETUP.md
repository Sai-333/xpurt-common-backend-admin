# Docker Setup Guide

## Quick Start

### Option 1: Minimal Setup (Recommended for first-time setup)

Just PostgreSQL and Kafka:

```bash
docker compose -f docker-compose.minimal.yml up -d
```

### Option 2: Full Setup

All services (PostgreSQL, Kafka, Elasticsearch, MinIO):

```bash
docker compose up -d
```

## Troubleshooting

### Network/Timeout Issues

If you're experiencing timeout issues pulling images:

1. **Check Docker connection:**
   ```bash
   docker info
   ```

2. **Try pulling images individually:**
   ```bash
   docker pull postgres:14-alpine
   docker pull confluentinc/cp-zookeeper:7.5.0
   docker pull confluentinc/cp-kafka:7.5.0
   ```

3. **Use minimal setup first:**
   ```bash
   docker compose -f docker-compose.minimal.yml up -d
   ```

4. **Check if ports are already in use:**
   ```bash
   # Check PostgreSQL
   lsof -i :5432
   
   # Check Kafka
   lsof -i :9092
   
   # Check Elasticsearch
   lsof -i :9200
   ```

### Start Services Individually

If you only need specific services:

```bash
# Just PostgreSQL
docker compose up -d postgres

# PostgreSQL + Kafka
docker compose up -d postgres zookeeper kafka
```

### View Logs

```bash
# All services
docker compose logs -f

# Specific service
docker compose logs -f postgres
docker compose logs -f kafka
```

### Stop Services

```bash
# Stop all
docker compose down

# Stop and remove volumes (⚠️ deletes data)
docker compose down -v
```

## Service URLs

Once running:

- **PostgreSQL**: `localhost:5432`
  - Database: `xpurt_db`
  - User: `postgres`
  - Password: `postgres`

- **Kafka**: `localhost:9092`

- **Zookeeper**: `localhost:2181`

- **Elasticsearch**: `http://localhost:9200` (if using full setup)

- **MinIO**: 
  - API: `http://localhost:9000`
  - Console: `http://localhost:9001`
  - User: `minioadmin`
  - Password: `minioadmin`

## Health Checks

Check if services are running:

```bash
# PostgreSQL
docker compose exec postgres pg_isready -U postgres

# Kafka
docker compose exec kafka kafka-broker-api-versions --bootstrap-server localhost:9092

# Elasticsearch (if running)
curl http://localhost:9200/_cluster/health
```

## Alternative: Use Local Services

If Docker is causing issues, you can run services locally:

### PostgreSQL (macOS)
```bash
brew install postgresql@14
brew services start postgresql@14
createdb xpurt_db
```

### Kafka (macOS)
```bash
brew install kafka
brew services start zookeeper
brew services start kafka
```

Then update your `application.yml` files to point to local services.

