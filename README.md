# Книгарня

REST API для каталогу книг на Spring Boot. Дані зберігаються в PostgreSQL, схема й початкові
дані ведуться міграціями Liquibase.

## Запуск

Потрібні Java 21 і запущений Docker.

```
docker compose up -d
./mvnw spring-boot:run
```

API: http://localhost:8080/api/books. Приклади запитів — у `requests.md`.

Переглянути журнал міграцій:

```
docker exec -it bookstore-postgres psql -U bookstore -d bookstore \
  -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"
```

Чиста база з нуля:

```
docker compose down -v && docker compose up -d
```

### Без бази

Той самий API можна запустити зі сховищем у пам'яті, без Docker:

```
./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
```

## Тести

```
./mvnw test
```

Модульні й зрізові тести працюють без бази. Інтеграційні піднімають PostgreSQL через
Testcontainers, тому для них потрібен запущений Docker.

## Міграції

Схему й дані створює Liquibase (`ddl-auto: validate`), набір змін — у
`src/main/resources/db/changelog`. Застосований changeSet не редагують: Liquibase зберігає
його контрольну суму й при зміні вже застосованого не стартує. Нові дані додають окремим
changeSet.
