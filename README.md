# Spy

## Create database

- PostgreSQL

```sh
pgcli -U postgres -d postgres -h localhost -W
```

```sh
CREATE ROLE spy WITH LOGIN NOSUPERUSER CREATEDB NOCREATEROLE INHERIT NOREPLICATION CONNECTION LIMIT -1 PASSWORD 's'
```

```sh
pgcli -U spy -d postgres -h localhost -W
```

```sh
create database spy
```

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
gradle quarkusDev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## API documentation

Swagger UI is available at <http://localhost:8080/q/swagger-ui> and the OpenAPI document at <http://localhost:8080/q/openapi>. Swagger UI is also served in packaged mode (see `quarkus.swagger-ui.always-include` in `src/main/resources/application.properties`).

## Authentication

All endpoints except `GET /ping` require the `X-API-KEY` header. Configure the expected token with the `API_KEY` environment variable (or the `app.api-key` property). When the configured key is blank, protected endpoints return `401 Unauthorized`.

```shell script
API_KEY=my-secret-token gradle quarkusDev
curl -H 'X-API-KEY: my-secret-token' http://localhost:8080/stadistic
```

In Swagger UI, click **Authorize**, enter the key in the `X-API-KEY` field, and Swagger UI will send it with every request. The OpenAPI document declares the scheme, marks all operations as protected, and leaves `GET /ping` public.

## Packaging and running the application

The application can be packaged using:

```shell script
gradle build
```

It produces the `quarkus-run.jar` file in the `build/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `build/quarkus-app/lib/` directory.

The application is now runnable using `java -jar build/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
gradle build -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar build/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
gradle build -Dquarkus.native.enabled=true
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
gradle build -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
```

Format source code using Spotless plugin:

```shell script
gradle spotlessApply
```
