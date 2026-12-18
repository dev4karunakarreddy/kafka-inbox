# Kafka Inbox

A Java 21 Spring Boot demo with one Kafka broker in KRaft mode.
Docker Compose builds the app with Maven and waits for Kafka to become healthy.

## Run

```sh
docker compose up --build -d
docker compose logs -f app
```

Once Spring Boot starts, press Ctrl+C to leave the log stream.

```sh
curl -i http://localhost:8080/messages -H 'Content-Type: application/json' -d '{"text":"Hello Kafka"}'
curl http://localhost:8080/messages
```

POST accepts nonblank text up to 1,000 UTF-16 code units. The producer uses
a generated UUID as the Kafka key and the text as the value. HTTP 202 means
Kafka acknowledged the write to `inbox.messages`. The listener runs
asynchronously, so repeat GET if the new message hasn't appeared yet.

GET returns the last 50 consumed messages, newest first. This list lives in
memory and clears on app restart. The consumer resumes from committed offsets.
The single broker uses plaintext and ephemeral storage for local development.

## Verify and stop

```sh
python3 smoke.py
docker compose down
```

The smoke test checks blank input rejection and polls for the published ID and text.

## Run Spring Boot from your IDE

With the full stack stopped, run `docker compose up -d kafka`. Start
`demo.InboxApplication` with Java 21 or run `mvn spring-boot:run`.
Host clients use `localhost:9092`. Compose clients use `kafka:29092`.
