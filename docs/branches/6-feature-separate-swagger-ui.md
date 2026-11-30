# feature/separate-swagger-ui

## Цел
Gateway да не събира трите спецификации в една страница.

## Направено
- Махнат е общият Swagger и маршрутите `/docs/**`.
- Всеки сервиз си има UI на собствения порт: `8081`, `8082`, `8083`, път `/index.html`.

## Как се тества
`http://localhost:8080/index.html` вече не е Swagger.
