# Книгарня

Навчальний застосунок на Spring Boot: REST API для каталогу книг. Проєкт ведеться з Модуля 1
і доріс до роботи з PostgreSQL. Сутність — `Book`.

Стек: Java 21, Spring Boot 3.4.13, Spring Data JPA, PostgreSQL (у Docker), Liquibase,
Testcontainers.

## Запуск

Потрібні Java 21 і запущений Docker.

```bash
docker compose up -d        # підняти PostgreSQL
./mvnw spring-boot:run      # застосунок на http://localhost:8080
```

Liquibase застосує міграції при старті (у логах видно `ChangeSet ... ran successfully`).
Перелік книг: `http://localhost:8080/api/books`. Приклади всіх запитів — у `requests.md`.

Перевірити, що схему й дані створив саме Liquibase:

```bash
docker exec -it bookstore-postgres psql -U bookstore -d bookstore \
  -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"
```

Чиста база з нуля:

```bash
docker compose down -v && docker compose up -d
```

### Варіант без бази (режим Модуля 1)

Щоб запустити те саме API зі сховищем у пам'яті, без Docker і PostgreSQL:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
```

У цьому профілі активується `InMemoryBookRepository`, а дані наповнює `BookSeeder`. Сервіс і
контролер при цьому ті самі — змінюється лише реалізація репозиторію.

## Тести

```bash
./mvnw test
```

Модульні (`BookServiceImplTest`, `BookMapperTest`) і зрізовий (`BookControllerTest`) працюють
без бази. Інтеграційні (`BookApiIntegrationTest`, `LiquibaseMigrationIntegrationTest`,
`BookstoreApplicationTests`) піднімають реальний PostgreSQL через Testcontainers, тому для них
потрібен Docker. Ryuk вимкнено в `pom.xml` (Rancher Desktop); після `kill -9` контейнери,
що залишились, чистяться вручну.

## Де яке завдання

**pz 1.3 — CRUD власної сутності.** П'ять ендпоінтів (`BookController`), шари з інтерфейсами
(`BookRepository`, `BookService`), окремі DTO (`BookCardDto`, `BookDetailDto`, `BookRequest`),
фільтр за жанром, сідер зі стартовими книгами. Неіснуючий id дає 404.

**pz 1.5 — тести та обробка помилок.** Модульні тести сервісу й мапера (Mockito), зрізовий тест
контролера (`@WebMvcTest` + `MockMvc`), валідація вхідного DTO (`@NotBlank`, `@Positive`,
`@Valid`) і єдиний формат помилки через `GlobalExceptionHandler` + `ErrorResponse` (404 і 400).

**gz 2.1 — PostgreSQL і JPA.** `docker-compose.yml`, `Book` як `@Entity`, JPA-репозиторій
(`BookJpaRepository`) і адаптер (`JpaBookRepositoryAdapter`, `@Primary`) за тим самим доменним
інтерфейсом; in-memory лишилась під профілем `inmemory`. Транзакції на сервісі й матеріалізація
лінивої колекції `tags` у мапері. Наскрізний тест іде проти реального Postgres.

**gz 2.2 — міграції Liquibase, пагінація.** `ddl-auto: validate`, набір змін у
`db/changelog` (створення таблиць, два seed-changeSet'и), пагінований ендпоінт
`GET /api/books/page` з сортуванням (`Pageable`/`Page`/`PageDto`), тест міграцій.

## Звіт про покриття тестами (pz 1.5)

Покрито:

- сервіс: `findAll` зі жанром і без, `findById` для наявної й відсутньої книги, `create`,
  `update` наявної й відсутньої, `delete` наявної й відсутньої;
- маппер: `toCard`, `toDetail` (разом із tags), `toDomain`;
- контролер: список, деталі, 404 зі структурованим тілом, створення 201, 400 на невалідному
  тілі, оновлення 200/404, видалення 204/404, сторінка `/page`, список жанрів;
- наскрізно (проти реальної БД): фільтри, пагінація, сортування, повний цикл create→read→delete.

Не покрито свідомо:

- геттери/сеттери й record-DTO — тривіальні, не містять логіки;
- сам шар JPA-запитів окремими юніт-тестами не перевіряється: `@Query` має сенс лише проти
  реальної БД, тому він покритий наскрізними тестами, а не моками.

## Поведінка при зміні застосованого changeSet (gz 2.2)

Liquibase зберігає контрольну суму (checksum) кожного застосованого changeSet у таблиці
`DATABASECHANGELOG`. Якщо відредагувати вміст уже застосованого changeSet (наприклад виправити
ціну в `002-seed-books`) і перезапустити застосунок проти тієї самої бази, старт впаде з
помилкою невідповідності контрольної суми (`Validation Failed ... checksum changed`). Тому
застосовані зміни не редагують — додають новий changeSet. Саме так зроблено з додатковими
книгами: вони лежать окремим файлом `003-seed-more-books.yaml`, а не правкою `002`.
