# Service Specification: API Gateway Service
**Автор:** Александр Кузив  
**Проект:** <a href="https://github.com/makklays/secure-credit-hub">Secure Credit Hub</a>

## 1. Business Capability & Domain (Бизнес-контекст)
* **Domain (DDD Context):** Укажите, к какому ограниченному контексту (Bounded Context) относится сервис (например, `API Management & Routing` или `Currency Exchange Core`).
* **Responsibility:** Краткое описание бизнес-задачи. *Пример: Служит единой точкой входа для клиентов системы Secure Credit Hub. Обеспечивает сквозную безопасность, маршрутизацию, сквозное логирование (Correlation ID) и устойчивость к сбоям при интеграции с сервисом Валют и Статистики.*

## 2. Architectural Design Decisions (Архитектурные решения)
*Здесь я говорю как **Software Architect**, объясняю «Почему» я сделал именно так.*

* **Communication Style:** Синхронный HTTP (WebClient) для критических бизнес-транзакций (Обновление курсов, Сага) и Реактивный неблокирующий для транзакций и авторизации.
* **Resilience Patterns:**
    * `Circuit Breaker` (Резистентность к каскадным падениям целевых сервисов).
    * `Retry` (Повтор запросов при кратковременных сетевых сбоях).
* **Data Isolation:** Сервис является stateless (без собственной базы данных) ИЛИ имеет изолированную БД `gateway_db` (PostgreSQL) для ведения логов интеграционных сбоев (DLQ / Failures).

## 3. API & Integration Contracts (Контракты и Эндпоинты)
*Здесь я говорю как **Team Lead**, фиксирую правила для разработчиков.*

### HTTP Endpoints - Users

| Method       | Path                                         | Auth Required | Roles | Description |
|:-------------|:---------------------------------------------|:--------------|:------| :--- |
| `GET`        | `/api/v1/users/test`                         | No            | -     | Проверка доступности контроллера |
| `POST`       | `/api/v1/users/registration`                 | No            | -     | Регистрация нового пользователя и выдача пары токенов |
| `POST`       | `/api/v1/users/login`                        | No            | -     | Аутентификация пользователя и выдача пары токенов |
| `POST`       | `/api/v1/users/refresh-token`                | No            | -     | Выпуск новой пары токенов по валидному `Refresh Token` |
| `GET`        | `/api/v1/users/check-role`                   | No            | -     |  |
| `GET`        | `/api/v1/users/user`                         | No            | -     |  |
| `GET`        | `/api/v1/users/admin`                        | No            | -     |  |

### HTTP Endpoints - Currencies

| Method       | Path                                         | Auth Required | Roles | Description |
|:-------------|:---------------------------------------------|:--------------|:------| :--- |
| `GET`        | `/api/v1/currencies/test`                    | Yes           | -     |  |
| `GET`        | `/api/v1/currencies/list-12`                 | Yes           | -     |  |
| `GET`        | `/api/v1/currencies/code-currency/{code}`    | Yes           | -     |  |
| `PUT`        | `/api/v1/currencies/update-currency/{code}`  | Yes           | -     |  |
| `POST`       | `/api/v1/currencies/sync/ecb`                | Yes           | -     |  |

### HTTP Endpoints - Credit Card

| Method | Path                                     | Auth Required | Roles | Description |
|:-------|:-----------------------------------------|:--------------|:------| :--- |
| `GET`  | `/api/v1/credit-cards/test`              | Yes           | -     |  |
| `POST` | `/api/v1/credit-cards`                   | Yes           | -     |  |
| `GET`  | `/api/v1/credit-cards/edit/{card_id}`    | Yes           | -     |  |
| `GET`  | `/api/v1/credit-cards/close/{card_id}`   | Yes           | -     |  |
| `GET`  | `/api/v1/credit-cards/{id}`              | Yes           | -     |  |
| `GET`  | `/api/v1/credit-cards/?recent`           | Yes           | -     |  |
| `POST` | `/api/v1/credit-cards/deposit-money`     | Yes           | -     |  |
| `POST` | `/api/v1/credit-cards/withdrawal-money`  | Yes           | -     |  |
| `POST` | `/api/v1/credit-cards/transfer-money`    | Yes           | -     |  |
| `GET`  | `/api/v1/loyalty/balance/{creditCardId}` | Yes           | -     |  |
| `POST` | `/api/v1/loyalty/earn`                   | Yes           | -     |  |
| `POST` | `/api/v1/loyalty/spend`                  | Yes           | -     |  |

### HTTP Endpoints - Payments

| Method | Path                       | Auth Required | Roles | Description |
|:-------|:---------------------------|:--------------|:------| :--- |
| `GET`  | `/api/v1/payments/test`    | Yes           | -     |  |
| `POST` | `/api/v1/payments/?recent` | Yes           | -     |  |
| `GET`  | `/api/v1/payments`         | Yes           | -     |  |
| `GET`  | `/api/v1/payments`         | Yes           | -     |  |
| `GET`  | `/api/v1/payments`         | Yes           | -     |  |

### HTTP Endpoints - Monitoring

| Method | Path                         | Auth Required | Roles | Description |
|:-------|:-----------------------------|:--------------|:------| :--- |
| `GET`  | `/api/v1/monitoring/test`    | Yes           | -     |  |
| `GET`  | `/api/v1/monitoring/health`  | Yes           | -     |  |
| `GET`  | `/api/v1/monitoring/status`  | Yes           | -     |  |
| `GET`  | `/api/v1/monitoring`         | Yes           | -     |  |
| `GET`  | `/api/v1/monitoring`         | Yes           | -     |  |


### Required Headers (Обязательные заголовки)
* `X-Correlation-ID`: Сквозной UUID для распределенного трассирования. Если не передан клиентом, генерируется шлюзом автоматически.

## 4. Distributed Transaction Management (Управление транзакциями / Сага)
*Описание логики распределенной транзакции, которую вы написали.*

* **Pattern:** Orchestration-based Saga (Синхронный оркестратор).
* **Happy Path (Успешный сценарий):**
    1. Валидация цен (`buy < sell`).
    2. Бэкап старого курса из `Currencies Service`.
    3. Обновление курса в `Currencies Service`.
    4. Отправка ивэнта `CURRENCY_RATE_UPDATED` в `Statistics Service`.
* **Compensating Transaction (Откат):** При сбое на шаге 3 или 4 вызывается метод `rollbackSaga()`, который возвращает старый курс назад и шлет эвент отката. При тотальном крахе сети инцидент пишется в локальный эндпоинт отказов `/api/v1/integration/failures` (DLQ).

## 5. Observability & Monitoring (Наблюдаемость)
* **Metrics:** Spring Boot Actuator (`/actuator/health`, `/actuator/metrics`).
* **Logs Pattern:** Все логи стандартизированы под формат `[Correlation-ID: {uuid}] [Service: GATEWAY-API] [Message]`.

## 6. Technical Debt & Future Roadmap (Технический долг)
*Показывает вашу зрелость как инженера. Что бы вы улучшили в следующей итерации.*
1. **Temporal Coupling:** Избавиться от блокирующих вызовов `.block()` на путях Саги и полностью перевести её на реактивные цепочки WebFlux.
2. **Asynchronous Saga:** Перевести координацию Саги с синхронного HTTP на асинхронные события через брокер сообщений (Kafka / RabbitMQ), чтобы развязать сервисы во времени.
3. **Caching:** Внедрить Redis для кэширования ответов `/base-currencies`, чтобы снизить нагрузку на сервис Валют.

