# 🏬 Retail Inventory System — Guia de Execução

## ✅ Pré-requisitos
- **Docker** (ou Podman)  

## 📂 Estrutura esperada do projeto
Este README assume que você está na **raiz do projeto `inventory/`** onde o presente arquivo se encontra:

---

### 3) Subir com Docker Compose
```
docker compose up --build -d
```
Alternativa com Podman:
```
podman compose up --build -d
```

### 4) Acessar as UIs
- **Swagger — Command API:** http://localhost:9095/swagger-ui/index.html  
- **Swagger — Query API:**   http://localhost:9096/swagger-ui/index.html  
- **Kafka UI:**              http://localhost:9093

### 5) Parar os serviços
```
docker compose down
```
Para remover volumes também:
```
docker compose down -v
```

### Para podman altere o nome do arquivo docker-compose.yml para podman-compose.yml também se usar a versão automática editar o arquivo build.sh ou build.ps1 e trocar o comando para o do podman

```
podman compose down
```
Para remover volumes também:
```
podman compose down -v
```

## 🧹 Encerrando
Para desligar todos os serviços:
```
docker compose down
```
Para desligar e remover volumes (inclui dados do Kafka):
```
docker compose down -v
```
