# English App Backend

Spring Boot 3.x backend starter for an English learning app.

## Stack

- Java 21
- Spring Boot
- PostgreSQL
- Flyway
- Spring Security
- JPA
- JWT-ready structure

## Run locally

1. Start PostgreSQL:

```bash
docker compose up -d
```

2. Run the application with the workspace-local Maven launcher:

```bash
.\mvnw.cmd spring-boot:run
```

3. Health check:

```bash
curl http://localhost:8080/api/health
```

Expected response:

```json
{"status":"ok"}
```

## Notes

- Database schema is managed by Flyway.
- Hibernate DDL generation is disabled.
- Authentication is intentionally open for now and ready for JWT expansion.

## Learning platform

- [Backend architecture and development guide](docs/backend-learning-platform.md)
- [Frontend API integration](docs/frontend-learning-api.md)
- [Swagger / OpenAPI guide](docs/swagger.md)

## Audio evaluation example

Upload an audio file to transcribe with Whisper and evaluate with Ollama:

```bash
curl -X POST "http://localhost:8080/api/speech/evaluate?includeRaw=true" \
  -F "file=@/path/to/audio.wav"
```

Evaluate by topic:

```bash
curl -X POST "http://localhost:8080/api/speech/evaluate?topicId=YOUR_TOPIC_UUID&includeRaw=true" \
  -F "file=@/path/to/audio.wav"
```

The Whisper request sends these multipart/form fields:

```text
file, model, language, prompt, response_format, temperature, timestamp_granularities, stream, hotwords, vad_filter
```

Required:
- `file`
- `model`

Optional:
- `language`
- `prompt`
- `response_format`
- `temperature`
- `timestamp_granularities`
- `stream`
- `hotwords`
- `vad_filter`

Example frontend call:

```ts
async function evaluateAudio(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch("/api/speech/evaluate?topicId=YOUR_TOPIC_UUID&includeRaw=true", {
    method: "POST",
    body: formData,
  });

  if (!response.ok) {
    throw new Error("Failed to evaluate audio");
  }

  return response.json();
}
```

Response shape:

```json
{
  "transcript": "Hello world",
  "evaluationEnglish": "Pronunciation is clear...",
  "evaluationVietnamese": "Phát âm khá rõ...",
  "topic": "General English speaking",
  "whisper": {
    "transcript": "Hello world",
    "raw": {}
  },
  "ollama": {
    "evaluationEnglish": "Pronunciation is clear...",
    "evaluationVietnamese": "Phát âm khá rõ...",
    "raw": {}
  }
}
```
# Learning platform

The modular-monolith learning MVP now includes catalog/content, enrollment, activity submission, aggregate progress, dashboard/streak reporting, roadmaps, and role-protected content creation. See [API documentation](docs/learning-platform-api.md) and [architecture](src/docs/learning-platform-architecture.md).
