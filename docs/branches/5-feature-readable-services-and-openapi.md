# feature/readable-services-and-openapi

## Цел
Swagger да се отваря на gateway и JWT проверката да е на стъпки.

## Направено
- `JwtValidator.validate` е разделен на парсване, алгоритъм и claims.
- Филтърът отделя публичния път от заявките с token.
- Swagger UI е на `http://localhost:8080/index.html` и събира спецификациите на cas, business и booking.
- Пътищата на UI и `/docs/**` са публични.

## Как се тества
```bash
mvn -q test
```
После отвори `http://localhost:8080/index.html`.
