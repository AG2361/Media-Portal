# Media Portal

Бэкенд системы управления контентом для медиапортала. REST API для работы со статьями, видео и подкастами.

**Технологии:** Java 21, Spring Boot 4.1, Spring Web MVC, Spring Data JPA (Hibernate), PostgreSQL 17, Flyway, Swagger/OpenAPI, Docker Compose, JUnit, Mockito, Testcontainers.

## Требования к окружению

- Docker с Docker Compose v2 (например, Docker Desktop), запущенный;
- Git;
- свободные порты `8080` (приложение) и `15432` (база данных).

Java и Maven для запуска не нужны: приложение собирается внутри Docker. Для запуска тестов нужен JDK 21, Maven ставить не требуется.

## Запуск

```shell
git clone https://github.com/AG2361/Media-Portal.git
cd Media-Portal
docker compose up --build -d
```

Команда собирает приложение, поднимает PostgreSQL, ждёт готовности базы и запускает приложение. Таблицы создаёт Flyway при старте. Первый запуск занимает несколько минут.

## Адреса

| Что | Адрес |
|---|---|
| API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Описание OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Проверка состояния | http://localhost:8080/actuator/health |
| PostgreSQL | `localhost:15432`, база `media_portal`, логин и пароль `media` |

Логин и пароль предназначены только для локального запуска.

## Остановка

```shell
docker compose down
```

Данные сохраняются. Чтобы удалить и их:

```shell
docker compose down -v
```

## API

Одинаковый набор методов для статей (`articles`), видео (`videos`) и подкастов (`podcasts`). На примере статей:

| Метод | Путь | Действие | Успех | Ошибки |
|---|---|---|---|---|
| POST | `/api/v1/articles` | создать | 201 | 400 |
| GET | `/api/v1/articles?page=0&size=20` | список по страницам | 200 | 400 |
| GET | `/api/v1/articles/{id}` | получить | 200 | 400, 404 |
| PUT | `/api/v1/articles/{id}` | изменить | 200 | 400, 404 |
| DELETE | `/api/v1/articles/{id}` | удалить | 204 | 400, 404 |

**Поля запросов:**

- статья: `title`, `body`, `author`, `publishedAt`;
- видео: `title`, `url`, `durationSeconds`;
- подкаст: `title`, `episodes`;
- эпизод: `number`, `title`, `audioUrl`, `durationSeconds`.

Эпизоды передаются внутри подкаста. При изменении подкаста список эпизодов заменяется целиком, номера эпизодов не должны повторяться.

**Ошибки** возвращаются в едином формате Problem Details:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Проверьте правильность заполнения полей",
  "instance": "/api/v1/articles",
  "errors": [
    { "field": "title", "message": "Заголовок обязателен" }
  ]
}
```

## Демонстрационный сценарий

Выполняется в Swagger UI: раскройте метод, нажмите **Try it out**, заполните поля и нажмите **Execute**.

1. **Создайте статью:** `POST /api/v1/articles`. Ответ 201, запомните `id`.

   ```json
   {
     "title": "Первая статья",
     "body": "Текст первой статьи",
     "author": "Александр",
     "publishedAt": "2026-12-22T10:00:00Z"
   }
   ```

2. **Получите её:** `GET /api/v1/articles/{id}`. Ответ 200.
3. **Создайте видео:** `POST /api/v1/videos`. Ответ 201.

   ```json
   {
     "title": "Первое видео",
     "url": "https://example.com/video.mp4",
     "durationSeconds": 120
   }
   ```

4. **Создайте подкаст с эпизодами:** `POST /api/v1/podcasts`. Ответ 201, запомните `id` подкаста.

   ```json
   {
     "title": "Подкаст о Java",
     "episodes": [
       { "number": 1, "title": "Введение", "audioUrl": "https://example.com/1.mp3", "durationSeconds": 600 },
       { "number": 2, "title": "Коллекции", "audioUrl": "https://example.com/2.mp3", "durationSeconds": 900 }
     ]
   }
   ```

5. **Замените эпизоды:** `PUT /api/v1/podcasts/{id}`. Ответ 200, остаются эпизоды 1 и 3.

   ```json
   {
     "title": "Подкаст о Java",
     "episodes": [
       { "number": 1, "title": "Введение, новая запись", "audioUrl": "https://example.com/1-new.mp3", "durationSeconds": 650 },
       { "number": 3, "title": "Потоки", "audioUrl": "https://example.com/3.mp3", "durationSeconds": 1200 }
     ]
   }
   ```

6. **Проверьте ошибки:** `GET /api/v1/articles/999999` возвращает 404, а `POST /api/v1/articles` с пустым `title` возвращает 400 с названием поля.
7. **Удалите подкаст:** `DELETE /api/v1/podcasts/{id}`. Ответ 204, эпизоды удаляются вместе с ним.

## Postman

Коллекция: [`postman/media-portal.postman_collection.json`](postman/media-portal.postman_collection.json).

В Postman нажмите **Import**, выберите файл и запустите коллекцию целиком через **Run**. `id` созданных записей подставляются автоматически, адрес приложения хранится в переменной `baseUrl`.

## Тесты

Нужны JDK 21 и запущенный Docker: для интеграционных тестов создаётся временный PostgreSQL.

```shell
./mvnw verify          # Linux и macOS
.\mvnw.cmd verify      # Windows
```

- **Модульные** (`*ServiceTest`): логика сервисов с заглушками репозиториев.
- **Интеграционные** (`*ApiTest`): запросы к API с настоящей базой, успешные и ошибочные сценарии.

## Структура проекта

```
src/main/java/com/example/mediaportal
├── controller   HTTP-методы и адреса
├── service      бизнес-логика и транзакции
├── repository   доступ к данным
├── entity       сущности JPA
├── dto          входные и выходные данные
├── mapper       преобразование между entity и DTO
└── exception    ошибки и их единый формат
src/main/resources/db/migration   миграции Flyway
```

**Модель данных.** Общие поля (`id`, тип, заголовок, даты) хранятся в таблице `content`, остальные в `article`, `video` и `podcast`. Поэтому `id` уникален среди всего контента. Подкаст связан с эпизодами отношением «один ко многим».
