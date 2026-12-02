# Microloan Processing System

Двухсервисная система приёма и скоринга микрозаймов на базе Spring Boot, Hibernate, PostgreSQL, Redis, MinIO и Camunda BPM 7.

## Архитектура

Проект состоит из двух сервисов, работающих с общей БД `bankdb` и общим кэшем Redis:

1. **`application-service` (`:8080`)** — точка входа для клиентов:
   * регистрация и управление пользователями, выдача JWT-токенов;
   * приём заявок на заём (`status = IN_PROGRESS`), прикрепление документов (MinIO / БД / локально);
   * запись заявки в общий Redis-кэш (`applications`) и запуск процесса скоринга в Camunda по REST API;
   * схема БД накатывается через Liquibase ([master-changelog.xml](application-service/src/main/resources/db/changelog/master-changelog.xml)).
2. **`scoring-service` (`:8081`)** — движок принятия решений со встроенной Camunda 7 (`camunda-bpm-spring-boot-starter-rest`):
   * чтение заявки из Redis-кэша (при промахе — из PostgreSQL с прогревом кэша);
   * проверка правил скоринга в BPMN-шлюзах: сумма `1000..30000`, срок `3..30` дней, возраст клиента `18..60` лет (при повторном запуске уже решённой заявки срабатывает шлюз `Gateway_CheckDecisionExists`);
   * сохранение факта решения в таблицу `decisions` (`ACCEPTED` / `DECLINED` с причиной), обновление статуса заявки в `applications` и обновление записи в Redis-кэше (`@CachePut`);
   * периодический процесс `stuck-applications` (`R/PT10M` + Call Activity → `application-scoring`) — `FindStuckApplicationsDelegate` выбирает заявки в статусе `IN_PROGRESS` старше заданного порога (`created_at`) без записи в `decisions` и отправляет их на скоринг.

## Стек технологий

* **Java 17**, **Maven**
* **Spring Boot 4.0.6** (`application-service`) и **Spring Boot 3.4.4** (`scoring-service`)
* **Camunda Platform 7.23.0** (Embedded Process Engine + REST API)
* **PostgreSQL** + **Hibernate** (`SessionFactory`, без Spring Data JPA)
* **Liquibase 5** (инициализация схемы БД в `application-service`)
* **Redis** (общий read-through кэш заявок без `@class`)
* **MinIO** (S3-хранилище документов)
* **Spring Security + OAuth2 Resource Server (JWT)**
* **MapStruct**, **Lombok**, **Springdoc OpenAPI 3.0.3**
* **Docker / Docker Compose**, **JUnit 5 + Mockito**

## Предварительные требования

* JDK 17 и Maven 3.8+ (для локального запуска или тестов)
* Docker и Docker Compose

## Запуск

### Вариант 1: всё через Docker Compose

В корне проекта описаны сервисы `postgres` (`5433` на хосте → `5432` в контейнере, чтобы не конфликтовать с локальным PostgreSQL), `redis` (`6379`), `minio` (`9000`/`9001`), `app` (`8080`) и `scoring` (`8081`):

```bash
docker compose up --build
```

При первом запуске на пустой БД `app` накатит схему через Liquibase, а `scoring` автоматически создаст таблицы Camunda (`ACT_*`).

### Вариант 2: инфраструктура в Docker, сервисы локально

1. Поднимите PostgreSQL (будет доступен на порту `5433`), Redis и MinIO:
   ```bash
   docker compose up -d postgres redis minio
   ```
2. Первым запустите `application-service` (создаст таблицы БД):
   ```bash
   cd application-service
   DB_URL=jdbc:postgresql://127.0.0.1:5433/bankdb mvn spring-boot:run
   ```
3. Вторым запустите `scoring-service`:
   ```bash
   cd scoring-service
   DB_URL=jdbc:postgresql://127.0.0.1:5433/bankdb mvn spring-boot:run
   ```

При использовании внешнего локального PostgreSQL (вместо контейнера `postgres`) создайте базу `bankdb` и пользователя `bank_user`:

```sql
CREATE USER bank_user WITH PASSWORD '1234';
CREATE DATABASE bankdb OWNER bank_user;
\c bankdb
CREATE SCHEMA IF NOT EXISTS public AUTHORIZATION bank_user;
GRANT ALL ON SCHEMA public TO bank_user;
ALTER USER bank_user SET search_path TO public;
```

При необходимости схему Liquibase можно прогнать вручную из `application-service`:

```bash
mvn process-resources liquibase:update
```

## API и инструменты проверки

* **Swagger UI (`application-service`):** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
* **MinIO Console:** [http://localhost:9001](http://localhost:9001) (`minioadmin` / `minioadmin`)
* **Camunda REST API (`scoring-service`):** `http://localhost:8081/engine-rest`
  * список задеплоенных процессов: `GET /engine-rest/process-definition`
  * история переменных: `GET /engine-rest/history/variable-instance`

### Основные эндпоинты `application-service`

* `POST /api/users` — создание пользователя (JSON, открытый эндпоинт).
* `POST /api/auth/token` — получение JWT-токена по `username` и `password` (открытый эндпоинт).
* `POST /api/applications` — создание заявки на заём (`multipart/form-data`, требует `Authorization: Bearer <token>`, запускает скоринг в `scoring-service`).
* `GET /api/applications/findByUser`, `GET /api/applications`, `GET /api/applications/accepted` — просмотр заявок и их итоговых статусов (`IN_PROGRESS`, `ACCEPTED`, `DECLINED`).
* `GET /api/photos/findById/{photoId}` — скачивание прикреплённых фотографий.

## Тесты

Юнит-тесты (без контекст-тестов, требующих запущенный PostgreSQL):

```bash
cd scoring-service && mvn test -Dtest='!*ApplicationTests'
cd application-service && mvn test -Dtest='!*DemoApplicationTests'
```
