# feature/modern-junit-suite

## Цел
Таблица с отказани token-и, във формат за interview.

## Направено
- `JwtRejectionExamplesTest`: `@MethodSource` с четири отказа — счупен текст, чужд подпис, изтекъл token, липсващ `sub`.
- Characterization на 401 JSON от предишния бранч остава.

## Как се тества
```bash
mvn -q -Dtest=JwtRejectionExamplesTest test
```
