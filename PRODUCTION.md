# Production

## PostreSQL

- /var/lib/postgres/data/pg_hba.conf

```
# TYPE  DATABASE        USER            ADDRESS                 METHOD

# "local" is for Unix domain socket connections only
local   all             postgres                                peer
local   all             spy                                   trust
# IPv4 local connections:
host    all             all             172.17.0.1/16           scram-sha-256
host    all             all             127.0.0.1/32            scram-sha-256
# IPv6 local connections:
host    all             all             ::1/128                 scram-sha-256
# Allow replication connections from localhost, by a user with the
# replication privilege.
local   replication     all                                     peer
host    replication     all             127.0.0.1/32            scram-sha-256
host    replication     all             ::1/128                 scram-sha-256
```

- /var/lib/postgres/data/postgresql.conf

```
listen_addresses = 'localhost,172.17.0.1'
```

## Create database

## Build jar
```shell
gradle build
```
## Docker
Run the application in a docker container using:
```shell
docker compose up -d
```
or
```shell
docker compose up -d --build
```
Stop the application using:
```shell
docker compose down
```
