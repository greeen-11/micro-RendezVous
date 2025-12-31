# Micro RendezVous - Microservices Platform

This project implements a microservices-based appointment platform with Docker and Kubernetes, plus optional gateway, monitoring, and logging stacks.

## Services
- auth-service (port 8085)
- service-directory-service (port 8081)
- booking-service (port 8082)
- queue-service (port 8083)
- web-portal (port 8084)

## Docker Compose (base stack)
```bash
docker compose up -d
```

Health checks:
```bash
curl.exe http://localhost:8081/actuator/health
curl.exe http://localhost:8082/actuator/health
curl.exe http://localhost:8083/actuator/health
```

Auth service actuator uses basic auth:
```bash
curl.exe -u admin:Password123 http://localhost:8085/actuator/health
```

Open UI:
```bash
start http://localhost:8084
```

## API Gateway (NGINX)
Runs a simple reverse proxy that routes:
`/api/auth`, `/api/services`, `/api/bookings`, `/api/queues`, and `/` (web portal).

```bash
docker compose -f docker-compose.yml -f docker-compose.gateway.yml up -d
```

Gateway URL: `http://localhost:8080`

## Observability (Prometheus + Grafana)
```bash
docker compose -f docker-compose.yml -f docker-compose.observability.yml up -d
```

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (admin/admin)

## Logging (Elastic Stack)
```bash
docker compose -f docker-compose.yml -f docker-compose.logging.yml up -d
```

- Elasticsearch: `http://localhost:9200`
- Kibana: `http://localhost:5601`

If Kibana shows no data, create a data view for `filebeat-*`.

## Kubernetes (Minikube)
```bash
kubectl apply -f k8s
kubectl apply -f k8s/monitoring-prometheus.yaml
kubectl apply -f k8s/monitoring-grafana.yaml
kubectl -n appointments get pods
```

Gateway URL (API + UI):
```bash
minikube service -n appointments nginx-gateway --url
```

Grafana:
```bash
minikube service -n appointments grafana --url
```

Prometheus:
```bash
minikube service -n appointments prometheus --url
```

Ingress (optional):
```bash
minikube addons enable ingress
minikube ip
```
Add `MINIKUBE_IP appointments.local` to `C:\\Windows\\System32\\drivers\\etc\\hosts`,
then open `http://appointments.local`.

Note: If MySQL runs on your host, `host.docker.internal` may need
to become `host.minikube.internal` in K8s env vars.

## CI/CD (GitLab CI)
Pipeline file: `.gitlab-ci.yml`

It builds each service and creates Docker images. The Docker build job
requires a GitLab Runner with Docker-in-Docker enabled.
