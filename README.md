# Distributed File Storage System

A self-hosted distributed file storage system built with 
Spring Boot and React — implementing core internals of 
cloud storage like Amazon S3 and HDFS from scratch.

## Features
- File Chunking — splits uploads into 5MB blocks
- SHA-256 Deduplication — identical content stored once
- AES-256-GCM Encryption — all chunks encrypted at rest
- 3-node MinIO Distribution — modulo-based chunk placement
- Replication Factor 2 — fault tolerant downloads
- Self-Healing Scheduler — auto re-replication on node failure
- React Dashboard — live node health monitoring

## Tech Stack
| Layer | Technology |
|-------|------------|
| Backend | Spring Boot 3, Spring Security, JWT |
| Storage | MinIO x3 (Docker) |
| Database | MySQL |
| Frontend | React, TailwindCSS, Axios |
| Infra | Docker Compose |

## How to Run

### 1. Start Infrastructure
```bash
docker compose up -d
```

### 2. Start Backend
Open `backend/` in IntelliJ → Run `BackendApplication.java`

### 3. Start Frontend
```bash
cd frontend
npm install
npm run dev
```

### 4. Open
- App: http://localhost:5173
- MinIO Node 1: http://localhost:9011
- MinIO Node 2: http://localhost:9022
- MinIO Node 3: http://localhost:9033

## Future Scope
- Consistent Hashing Ring
- Streaming chunking for large files
- Per-user encryption keys
- Client-side encryption (Web Crypto API)
