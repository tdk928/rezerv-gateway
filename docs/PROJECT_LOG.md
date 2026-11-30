# PROJECT LOG — rezerv-gateway

> Хроника на всички branches/PR-и. Най-новите отгоре.
> Формат: `N. branch-name — обобщение`. Детайли: `docs/branches/<branch-name>.md`.

6. **feature/separate-swagger-ui** — Махнат е общият Swagger. Всеки сервиз си има страница. Детайли: `docs/branches/6-feature-separate-swagger-ui.md`.

5. **feature/readable-services-and-openapi** — Swagger UI на `/index.html` и JWT проверката е на стъпки. Детайли: `docs/branches/5-feature-readable-services-and-openapi.md`.

4. **feature/request-logs** — Лог за публична заявка, успешен JWT и отказан token. Детайли: `docs/branches/4-feature-request-logs.md`.

3. **feature/modern-junit-suite** — Interview таблица с отказани JWT: счупен текст, чужд подпис, изтекъл token, липсващ `sub`. Детайли: `docs/branches/3-feature-modern-junit-suite.md`.

2. **feature/characterization-contracts** — Characterization на 401 JSON договора и подмяната на подправен `X-User-Id`. Детайли: `docs/branches/2-feature-characterization-contracts.md`.

1. **feature/gateway-core** — Първоначален gateway: routing към cas/business/booking (StripPrefix на `/api`), HS256 JWT валидация с 401 в единния error формат, context headers (`X-User-Id`, `X-User-Roles`, `X-Company-Id`, `X-Correlation-Id`) + anti-spoofing, Redis rate limit per IP (20 req/s, burst 40), `companyId` claim coerce към string, 14 unit теста, Postman колекция. Детайли: `docs/branches/feature-gateway-core.md`.
