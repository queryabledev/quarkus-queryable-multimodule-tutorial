# Quarkus Queryable multimodule tutorial

Runnable Maven multimodule application for [Quarkus Queryable](https://queryable.dev/docs/quarkus-queryable.html#multimodule), starting from the [single-module tutorial](https://github.com/queryabledev/quarkus-queryable-tutorial/tree/main).

Each JPA entity lives in its own Maven module. The Quarkus application module depends on those jars, indexes them, and exposes the generated REST API against H2.

| Module | Role |
| --- | --- |
| `team` | `Team` entity, `@QRs("/api/teams")` |
| `developer` | `Developer` entity, `DeveloperResource`, `DeveloperFilter`, `DeveloperListener` |
| `project` | `Project` entity, `@QRs("/api/projects")` |
| `app` | Quarkus runtime, H2, security, OpenAPI, `AppResource`, audit REST endpoint, tests, Docker |

This project uses:

- Quarkus `4.0.2.1`
- Queryable `4.0.8`
- Java 25
- H2 in-memory

## Prerequisites

- Java 25+
- Maven 3.9+ (or the included `./mvnw` wrapper)
- Docker, if you want to run the container image

## Why the entity modules generate a Jandex index

Queryable discovers `@QRs` from the combined Quarkus index. Sibling reactor jars are not always resolved through `quarkus.index-dependency`, so each entity module runs the Jandex Maven plugin and writes `META-INF/jandex.idx`. The application still declares the documented index entries:

```properties
quarkus.index-dependency.team.group-id=dev.queryable.tutorial
quarkus.index-dependency.team.artifact-id=team
quarkus.index-dependency.developer.group-id=dev.queryable.tutorial
quarkus.index-dependency.developer.artifact-id=developer
quarkus.index-dependency.project.group-id=dev.queryable.tutorial
quarkus.index-dependency.project.artifact-id=project

quarkus.hibernate-orm.packages=dev.queryable.tutorial.team.model,dev.queryable.tutorial.developer.model,dev.queryable.tutorial.project.model
```

`@QRs` paths stay unique across modules: `/api/teams`, `/api/developers`, `/api/projects`.

## Build and test

```shell
./mvnw clean test
```

## Run in dev mode

From the repository root:

```shell
./mvnw -pl app -am quarkus:dev
```

Then try the generated API (user `alice`, password `secret` for `/api/developers`):

```shell
curl -u alice:secret 'http://localhost:8080/api/developers?like.surname=pi'
curl -u alice:secret 'http://localhost:8080/api/developers?obj.team_uuid=team-1'
curl -u alice:secret 'http://localhost:8080/api/developers?obj.project_uuid=proj-1'
curl 'http://localhost:8080/api/teams?like.tags=react,java'
curl 'http://localhost:8080/api/projects?like.name=query'
curl -u alice:secret 'http://localhost:8080/api/app'
curl -u alice:secret 'http://localhost:8080/api/app/teams/team-1'
```

Swagger UI: http://localhost:8080/q/swagger-ui

## Run the Docker image

Build everything inside Docker:

```shell
docker build -t quarkus-queryable-multimodule-tutorial .
docker run --rm -p 8080:8080 quarkus-queryable-multimodule-tutorial
```

Or package locally and use the Quarkus JVM Dockerfile:

```shell
./mvnw -pl app -am package
docker build -f app/src/main/docker/Dockerfile.jvm -t quarkus/quarkus-queryable-multimodule-tutorial-jvm app
docker run --rm -p 8080:8080 quarkus/quarkus-queryable-multimodule-tutorial-jvm
```

The same curl commands above work against the container.

## Project layout

```
team/          dev.queryable.tutorial.team.model
developer/     dev.queryable.tutorial.developer.model and .service.*
project/       dev.queryable.tutorial.project.model
app/           Quarkus application
  src/main/java/dev/queryable/tutorial/app/service/rs/
  src/main/resources/application.properties
  src/main/resources/data.sql
  src/test/java/dev/queryable/tutorial/app/
```
