# Docker Deployment Guide for NYX Jasper Creator

## Quick Start with Docker

### Build the Docker Image

```bash
docker build -t nyx-jasper-creator .
```

### Run with Docker

#### Option 1: Using docker run with environment variables

```bash
docker run -d \
  --name nyx-jasper-creator \
  -p 8080:8080 \
  -e ACTIVEMQ_BROKER_URL=tcp://energy.marmar.ovh:61616 \
  -e ACTIVEMQ_USERNAME=admin \
  -e ACTIVEMQ_PASSWORD=admin \
  -e ACTIVEMQ_QUEUE_NAME=nyx.jasper.queue \
  -e ACTIVEMQ_UPLOAD_QUEUE_NAME=JASPER_UPLOAD \
  -e ACTIVEMQ_STATUS_TOPIC=RPN_MODULE_INFO \
  -e REST_API_ENABLED=true \
  -e REST_API_PORT=8080 \
  -v $(pwd)/reports:/app/reports \
  -v $(pwd)/jasperdef:/app/jasperdef \
  nyx-jasper-creator
```

#### Option 2: Using docker-compose

```bash
# Start the service
docker-compose up -d

# View logs
docker-compose logs -f

# Stop the service
docker-compose down
```

#### Option 3: Using .env file

1. Copy the example environment file:
```bash
cp .env.example .env
```

2. Edit `.env` with your configuration

3. Run with docker-compose (it will automatically use .env):
```bash
docker-compose up -d
```

## Environment Variables

All configuration can be set via environment variables:

| Environment Variable | Default Value | Description |
|---------------------|---------------|-------------|
| `ACTIVEMQ_BROKER_URL` | `tcp://localhost:61616` | ActiveMQ broker URL |
| `ACTIVEMQ_USERNAME` | `admin` | ActiveMQ username |
| `ACTIVEMQ_PASSWORD` | `admin` | ActiveMQ password |
| `ACTIVEMQ_QUEUE_NAME` | `nyx.jasper.queue` | Queue name for report generation requests |
| `ACTIVEMQ_UPLOAD_QUEUE_NAME` | `JASPER_UPLOAD` | Queue name for template uploads |
| `ACTIVEMQ_STATUS_TOPIC` | `RPN_MODULE_INFO` | Topic for status messages |
| `STATUS_INTERVAL_SECONDS` | `5` | Interval for status updates in seconds |
| `MODULE_NAME` | `NYX_Jasper_Creator` | Module name |
| `MODULE_VERSION` | `1.0.0` | Module version |
| `JASPER_OUTPUT_DIRECTORY` | `reports` | Output directory for generated reports |
| `REST_API_ENABLED` | `true` | Enable/disable REST API |
| `REST_API_PORT` | `8080` | REST API port |

## Ports

- `8080` - REST API (mapped with `-p 8080:8080`)

## Volume Mounts

Mount these directories to persist data:

- `/app/reports` - Generated PDF reports
- `/app/jasperdef` - Uploaded JRXML templates

## Docker Commands

### View logs
```bash
docker logs -f nyx-jasper-creator
```

### Stop container
```bash
docker stop nyx-jasper-creator
```

### Remove container
```bash
docker rm nyx-jasper-creator
```

### Rebuild and restart
```bash
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```

## Health Check

The container includes a health check that verifies the application is running every 30 seconds.

Check health status:
```bash
docker inspect --format='{{.State.Health.Status}}' nyx-jasper-creator
```

## Troubleshooting

### Check application logs
```bash
docker logs nyx-jasper-creator
```

### Access container shell
```bash
docker exec -it nyx-jasper-creator sh
```

### Verify environment variables
```bash
docker exec nyx-jasper-creator env | grep ACTIVEMQ
```
