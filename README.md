# Orbis Dynamic Site Map

A scheduled microservice that dynamically generates and publishes XML sitemaps for the Orbis platform.

---

## Table of Contents

- [Architecture](#architecture)
- [Configuration](#configuration)
- [Running Locally](#running-locally)
- [Building](#building)
- [Deploying to the Server](#deploying-to-the-server)
- [Monitoring & Logs](#monitoring--logs)
- [Troubleshooting](#troubleshooting)

---

## Architecture

```
┌──────────────────────────────────────────┐
│           Spring Boot App (8081)         │
│                                          │
│  ┌────────────────┐  ┌─────────────────┐ │
│  │  Scheduler     │  │  SiteMapService │ │
│  │  (daily job)   │→ │  (orchestrator) │ │
│  └────────────────┘  └────────┬────────┘ │
│                               │          │
│              ┌────────────────┴──────┐   │
│              │                       │   │
│   ┌──────────▼──────────┐  ┌────────▼──┐ │
│   │  SiteMapDataService │  │FireStorage│ │
│   │  (MongoDB queries)  │  │Service    │ │
│   └──────────┬──────────┘  └────────┬─┘│
└──────────────┼─────────────────────┼───┘
               │                     │
        ┌──────▼──────┐    ┌─────────▼──────────┐
        │   MongoDB   │    │ Google Cloud Storage│
        │             │    │ (Firebase bucket)   │
        └─────────────┘    └────────────────────┘
```

---

## Configuration

### `application.yaml` (base)

| Property | Description |
|---|---|
| `server.port` | HTTP port (default: `8081`) |
| `spring.data.mongodb.database` | MongoDB database name |
| `google.storage.projectId` | GCP project ID |
| `google.storage.bucketName` | Firebase/GCS bucket name |
| `google.storage.credential-path` | Path to GCP service account JSON key file |

### `application-prod.yaml` (production overrides)

| Property | Description |
|---|---|
| `spring.data.mongodb.uri` | Full MongoDB connection string (includes host, port, credentials) |
| `app.job-enabled` | Enable/disable the scheduled job (`true`/`false`) |
| `app.job-delay-min` | Delay in minutes before the first job run after startup |
| `app.max-row-per-file` | Max URLs per sitemap file (default: `3000`) |
| `app.max-row-per-request` | Batch size for MongoDB pagination (default: `1000`) |
| `app.create-site-map-delay-days` | Cooldown in days before regenerating a type (default: `5`) |

> **Note:** The production MongoDB URI and GCP credentials contain secrets — never commit them to source control. They are mounted into the Docker container at runtime (see deployment below).

---

## Running Locally

### Prerequisites

- Java 17+
- Maven
- A running MongoDB instance (or access to the production URI — use with caution)
- A GCP service account JSON key with read/write access to the target bucket, placed at the path specified in `credential-path`

### How to run locally

Run the app with the `local` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The job will trigger after `job-delay-min` minutes and begin generating sitemaps.

---

## Building

```bash
mvn clean package -DskipTests
```

This produces `target/dynamic-site-map-0.0.1-SNAPSHOT.jar`.

---

## Deploying to the Server

### 1. Build the JAR

```bash
mvn clean package -DskipTests
```

### 2. Copy the JAR to the server

```bash
scp target/dynamic-site-map-0.0.1-SNAPSHOT.jar your-server:/home/orbis/artifactory/
```

### 3. Restart the Docker container

```bash
cd /home/orbis/docker
sudo docker-compose --file dynamic-site-map.yml up -d --force-recreate
```

The `--force-recreate` flag ensures the new JAR is picked up even if the image hasn't changed.

### Docker Compose

The `dynamic-site-map.yml` file on the server defines the container. It should mount:
- The JAR from `/home/orbis/artifactory/`
- The GCP credentials file into `/google/company-credentials.json` inside the container
- The production config (`application-prod.yaml`) or the relevant environment variables

If you need to inspect or modify the compose file:

```bash
cat /home/orbis/docker/dynamic-site-map.yml
```