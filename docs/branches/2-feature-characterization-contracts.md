# feature/characterization-contracts

## Цел
Да заключим 401 тялото и подмяната на context headers, без да проксираме към живи сервизи.

## Направено
- `GatewayErrorContractCharacterizationTest` вика `AuthenticationGlobalFilter` директно.
- Липсващ Authorization е 401 с точно полетата status, code, message, correlationId, timestamp.
- Валиден token заменя подправен `X-User-Id` с `sub` от token-а и слага `X-User-Roles`.

## Как се тества
```bash
mvn -q -Dtest=GatewayErrorContractCharacterizationTest test
```
