# Системная архитектура карточного сервиса

[Бизнес-правила](ARCHITECTURE.md) · [План квартала](BACKLOG.md) · [Целевой OpenAPI](src/main/java/card/contracts/quarter-api.yaml) · [Модель PostgreSQL](src/main/java/card/contracts/schema.sql)

В основе решения две схемы автора. [Поток обработки](src/main/java/card/contracts/diagrams/card-flow-original.png) и [связи данных](src/main/java/card/contracts/diagrams/card-er-original.png) сохранены в исходном виде. Ниже показана уточнённая модель. Это проект изменений. В исходной версии контроллер ещё использует `POST /cards/` для транзакции и временное хранилище. В SO4 маршрут переходит выпуску, в SO6 деньги получают путь с ID карты. Контракты в `src/main/java/card/contracts/` меняются вместе с реализацией соответствующего шага.

## От заявки к решению

```mermaid
sequenceDiagram
    actor U as Клиент
    participant I as integration
    participant DB as PostgreSQL
    participant K as Kafka
    participant P as processor
    participant A as accountant
    participant X as analytics
    U->>I: POST /cards/ или POST /cards/{id}
    I->>DB: Заявка, процесс, задачи, исходящая команда
    DB-->>I: Фиксация
    I-->>U: 202 + Location
    I->>K: card.commands.v1
    K->>P: IDs заявки, процесса, задачи и параметры
    P->>DB: Захват шага и чтение актуальных данных
    alt Выпуск
        P->>DB: Карта и счёт
    else Транзакция
        P->>DB: Проверка карты, блокировка счёта, решение
    end
    P->>DB: Завершение шагов, решение и исходящие сообщения
    P->>K: card.results.v1
    K->>I: Итог по заявке
    I->>DB: RETURN_RESULT, финал процесса и заявки
    U->>I: GET /applications/{id}
    I-->>U: Сохранённый JSON
    opt Денежное решение по счёту
        P->>K: card.events.v1
        K->>A: Событие транзакции
        A->>DB: Запись истории
    end
    K->>X: Независимое чтение card.results.v1
```

Сценарий показывает один возможный порядок доставки. История и аналитика не участвуют в завершении заявки. GET до фиксации результата возвращает PENDING. Контроллер передаёт типизированный запрос сервису, который сериализует его как JSON для payload. Processor получает параметры через Kafka и сам находит подготовленные шаги в общей схеме workflow.

## Приложения и запуск

| Компонент | Точка входа | Граница |
|---|---|---|
| `integration` | `card.integration.Main`, HTTP 8081 | Внешний API, заявка, создание процесса, выдача результата |
| `processor` | `card.processor.Main`, внутренний HTTP 8080 | Выполнение задач, клиент, карта, счёт, денежное решение |
| `accountant` | `card.accountant.Main` с SO6 | Асинхронная запись истории операций |
| `analytics` | `analytics/app.py` с AO1 | Kafka → ClickHouse, чтение через FastAPI |
| `UserFlux` | Отдельный Go-проект | Сценарии HTTP, параллелизм и отчёт о задержках |

Сохранить один Maven-проект на Java 21 с отдельными точками запуска Spring Boot. Сначала поднять PostgreSQL и Kafka, применить Flyway один раз, затем запустить нужные приложения. ClickHouse нужен только AO1. В DBO1 настроить схему через миграции и проверку JPA `validate`. Не запускать формирование таблиц из сущностей поверх Flyway.

## Пакеты и обязанности

Пути Java указаны относительно `src/main/java/card/<модуль>/`. Корневой POM собирает `library`, `kafka`, `integration` и `processor`. Общие ресурсы остаются в `src/main/resources/`. Модуль `integration` подключает их целиком, а `processor` берёт только `application.yaml`.

### library — общие типы

| Файл или пакет | Назначение |
|---|---|
| `enums/` | TransactionType для направления DEBIT или CREDIT, тип процесса и общие значения статусов |
| `utils/` | RandomUtil для генерации демонстрационных идентификаторов и номеров. Уникальность обеспечивает БД |
| `messaging/` | Конверты команд, результатов и событий с версией схемы и идентификаторами |

### kafka — общие настройки Kafka

| Файл или пакет | Назначение |
|---|---|
| `config/` | KafkaConsumerConfig и KafkaProducerConfig задают общие настройки потребителя и производителя |

### integration — заявки и внешний API

| Файл или пакет | Назначение |
|---|---|
| `Main.java` | Запуск публичного HTTP API |
| `api/` | ApplicationController разделяет выпуск и денежную операцию, читает статус. Обработчик ошибок выдаёт код и поле |
| `api/dto/` | Запросы выпуска и транзакции, подтверждение приёма и результат заявки |
| `validation/` | Проверка полей, ключа и точности суммы до создания заявки |
| `services/` | ApplicationService управляет регистрацией, повтором, чтением и применением результата |
| `workflow/` | Формирование шаблона процесса и выполнение RETURN_RESULT |
| `persistence/entity/` | JPA-сущности заявки, процесса, шага и исходящей команды |
| `persistence/repository/` | Поиск по ключу клиента, запись шагов и выборка outbox |
| `messaging/` | OutboxPublisher и ResultListener, проверка принадлежности результата заявке |

### processor — выполнение задач и деньги

| Файл или пакет | Назначение |
|---|---|
| `Main.java` | Запуск обработчика команд и внутреннего API |
| `api/` | AccountQueryController читает конкретный счёт по ID |
| `dto/` | Снимок счёта и результата операции |
| `domain/` | Card хранит номер, лимит и статус. Account хранит баланс и режим, применяет правила расчёта |
| `enums/` | AccountMode, CardStatus, PurchaseDecision |
| `validation/` | CardValidator предназначен для проверки данных при выпуске карты |
| `services/` | ClientService и AccountService получают ClientRepository и AccountRepository через конструкторы. По плану CardService выпускает карту, AccountService открывает счёт, проверяет доступность и выполняет движение под блокировкой |
| `dispatch/` | Dispatch запрашивает необработанные задачи по идентификатору заявки через DispatchRepository |
| `handlers/` | TaskHandler задаёт интерфейс обработчика, TaskKey объединяет имя задачи и действие |
| `persistence/entity/` | ClientEntity, AccountEntity и CardEntity отображают таблицы clients, accounts и cards схемы processor. По плану также хранятся решения, рабочие шаги и outbox |
| `persistence/repository/` | ClientRepository, AccountRepository и CardRepository предоставляют стандартные операции JpaRepository по строковому ID. По плану добавятся блокировки карты и счёта и поиск решения по команде |
| `messaging/` | CommandListener, публикация результатов и событий, настройки конкурентности SO7 |

### accountant — история

| Файл или пакет | Назначение |
|---|---|
| `Main.java` | Запуск подписчика событий |
| `messaging/` | Приём card.events.v1 собственной группой |
| `services/` | Проверка повтора и сопоставление события со строкой истории |
| `persistence/entity/` | TransactionEntity хранит параметры и снимок решения |
| `persistence/repository/` | Запись и сверка по event_id и operation_id |

### Другие каталоги

| Путь | Назначение |
|---|---|
| `src/main/java/card/contracts/` | Целевой OpenAPI в `quarter-api.yaml` и справочная модель PostgreSQL в `schema.sql` |
| `src/main/java/card/contracts/diagrams/` | Исходные схемы взаимодействия и связей данных |
| `src/main/java/card/contracts/{integration,processor,accountant}/` | HTTP-контракты и примеры сообщений по получателям |
| `src/main/resources/db/migration/` | Общая последовательность Flyway, базовая миграция DBO1 и расширения SO5, SO6 |
| `src/test/java/card/<модуль>/` | Модульные и интеграционные проверки сервисов |
| `src/test/java/card/scenarios/` | Полный путь заявки по HTTP и Kafka |
| `analytics/` | app.py для GET /stats, consumer.py для записи результатов, schema.sql для ClickHouse |
| `UserFlux/scripts/`, `UserFlux/internal/{agent,orchestrator,session}/` | Описание нагрузки, запуск исполнителей и метрики |

## Что хранится в PostgreSQL

| Таблица | Владелец и назначение |
|---|---|
| `processor.clients` | Реестр клиентов. Integration может проверить существование ID |
| `integration.applications` | Запрос клиента, ключ повтора, JSON, текущий статус и ответ. При выпуске номер заполняется после результата |
| `workflow.process` | Один процесс на заявку. Integration открывает и завершает его |
| `workflow.process_task` | Упорядоченные шаги. Processor меняет свои шаги и готовность следующего, integration исполняет последний |
| `processor.cards` | Уникальный номер, клиент, лимит и уникальная ссылка на счёт |
| `processor.accounts` | Знаковый баланс и согласованный режим. Клиент определяется через карту |
| `processor.command_results` | Одно сохранённое решение по команде, включая отказ |
| `accountant.transactions` | Проекция денежных решений с клиентом, счётом, суммой, направлением и фактическим движением |
| `integration.outbox`, `processor.outbox` | Сообщения, ожидающие отправки, и отметка публикации |

Общий экземпляр PostgreSQL позволяет использовать настоящие внешние ключи из рисунка. Отдельные символы БД на схеме взаимодействия представляют области данных приложений. Integration регистрирует процесс и задачи в своей транзакции. Processor имеет доступ к workflow и своим данным, не записывает ответ напрямую в applications. Accountant пишет только в свою схему. Прямой вызов чужого репозитория не требуется.

### ER-диаграмма

```mermaid
erDiagram
    CLIENTS ||--o{ APPLICATIONS : requests
    CLIENTS ||--o{ CARDS : owns
    CLIENTS ||--o{ TRANSACTIONS : initiates
    APPLICATIONS ||--|| PROCESS : starts
    PROCESS ||--|{ PROCESS_TASK : contains
    APPLICATIONS ||--o| CARDS : issues
    CARDS ||--|| ACCOUNTS : uses
    ACCOUNTS ||--o{ TRANSACTIONS : records
    APPLICATIONS ||--o| COMMAND_RESULTS : receives
    COMMAND_RESULTS ||--o| TRANSACTIONS : projects
    CLIENTS {
        text id PK
        text name
    }
    APPLICATIONS {
        text id PK
        text client_id FK
        text card_number
        jsonb payload
        text request_key
        text status
        jsonb result
    }
    PROCESS {
        text id PK
        text application_id FK
        text process_name
        text status
    }
    PROCESS_TASK {
        text id PK
        text process_id FK
        int step_no
        text task_name
        text status
    }
    CARDS {
        text id PK
        text number UK
        text client_id FK
        bigint limit_amount
        text account_id FK
        text application_id FK
        text status
    }
    ACCOUNTS {
        text id PK
        bigint balance
        text mode
    }
    COMMAND_RESULTS {
        text command_id PK
        text application_id FK
        text operation_id UK
        jsonb result
    }
    TRANSACTIONS {
        text id PK
        text client_id FK
        text account_id FK
        text operation_id FK
        bigint amount
        bigint balance_delta
        text type
        text status
    }
```

На ER показаны бизнес-сущности и результат команды. Служебные таблицы доставки и дополнительные ограничения приведены в [SQL](src/main/java/card/contracts/schema.sql). Выпуск создаёт одну карту только при успехе. У заявки транзакции нет новой карты. Каждая транзакция ссылается ровно на одного клиента и один счёт. Один клиент и один счёт могут иметь много транзакций.

Вместо Float на исходном рисунке денежные поля PostgreSQL используют bigint в копейках. HTTP принимает рубли, Java преобразует BigDecimal в целые копейки без округления и с проверкой переполнения. Число 12.30 соответствует 1230. Режим счёта CREDIT при отрицательном остатке, иначе DEBIT. Поле `limit_amount` принадлежит карте. JSON заявки хранится в jsonb. Номер карты остаётся строкой. В момент приёма заявки на выпуск его ещё нет.

## Процесс и задачи

| Процесс | Шаги processor | Шаг integration |
|---|---|---|
| CREATE_CARD | ISSUE_CARD → OPEN_ACCOUNT с SO5 | RETURN_RESULT |
| CARD_TRANSACTION | PROCESS_TRANSACTION | RETURN_RESULT |

1. При регистрации integration создаёт процесс RUNNING. Первый шаг READY, остальные BLOCKED. Команда содержит ID первого шага. Одинаковый ключ сопоставляется с нормализованным запросом с учётом пути. При конфликте уникальности перечитать сохранённую заявку и сравнить параметры.
2. Processor проверяет процесс и шаг по ID, имени и принадлежности. После блокировки переводит READY в RUNNING. Успех переводит шаг в DONE и следующий в READY. При выпуске выполняет оба рабочих шага одной транзакцией. С SO5 сначала резервирует номер, создаёт счёт и сохраняет карту со ссылкой на него.
3. При списании блокировать карту и связанный счёт в одном порядке. Проверять статус, владельца, сумму и актуальный баланс после захвата. Два обычных чтения при READ COMMITTED могут вернуть один старый остаток. Граница `@Transactional` сама по себе не исключает конкурирующих решений. Использовать `SELECT ... FOR UPDATE` и уникальный command_id. Согласовать изменения статуса карты с той же блокировкой.
4. Бизнес-отказ означает выполненную проверку DONE с результатом DECLINED. Неиспользованные рабочие шаги пропускаются со статусом SKIPPED. Для невосстановимой ошибки, например исчерпания попыток выделить уникальный номер, откатить изменения и отдельной транзакцией сохранить FAILED, причину и сообщение после проверки отсутствия готового решения. Для обоих исходов подготовить RETURN_RESULT.
5. Integration сверяет ID и тип ответа, блокирует заявку. Применяет результат, завершает RETURN_RESULT и переводит процесс в COMPLETED либо FAILED. Повтор того же результата ничего не меняет. Противоречивый результат требует разбора и не перезаписывает финал.

## Контракт Kafka

| Топик | Отправитель → получатели | Ключ и данные |
|---|---|---|
| `card.commands.v1` | integration → processor | application_id для выпуска, card_id для транзакции. command_id, application_id, process_id, task_id, process_name, client_id, created_at, payload |
| `card.results.v1` | processor → integration, независимо analytics | application_id. event_id, command_id, application_id, process_id, task_id, process_name, created_at, decided_at, status, reason и снимок результата |
| `card.events.v1` | processor → accountant | account_id. event_id, operation_id, application_id, client_id, account_id, type, amount, balance_delta, balance_after, status, reason, decided_at |

Все времена в UTC. В Kafka суммы передаются в целых копейках, в JSON клиента — в рублях. `task_id` результата ссылается на тот же начальный рабочий шаг, что и команда. Для выпуска payload содержит лимит, для транзакции — ID карты, тип и сумму. Результат выпуска несёт ID и номер карты, с SO5 также ID счёта. Денежное решение возвращает operation_id и снимок на момент обработки. Для чужой карты или отсутствующего счёта событие истории без владельца не выпускается.

Издатель передаёт сохранённые в outbox сообщения только после commit и отмечает отправку после подтверждения Kafka. Одна команда имеет одно решение, разные виды сообщений получают разные event_id. Subscriber подтверждает смещение после локальной фиксации. Повтор команды проверяется по command_id и содержимому. Повтор события истории проверяется по event_id и operation_id. Решение и строка истории не зависят от того, успела ли integration выполнить RETURN_RESULT.

При недоступности брокера повторяется та же отправка. При временной ошибке обработки транзакция откатывается, шаг снова доступен. Для повреждённой команды или несовместимых ID остановить обработку сообщения, зафиксировать партицию и смещение для разбора. Не превращать сетевую задержку в окончательный отказ.

## Проверка взаимодействия

Базовая конфигурация UFO1 использует одного исполнителя. В SO7 повторяются те же профили с 2 и 4 обработчиками с разными партициями. Сверяются число итогов, счёт, строки истории и p95 времени до решения. При падении между commit и подтверждением повторная доставка безопасна. Увеличение числа потоков не меняет допустимые денежные результаты.

Аналитика AO1 читает результат собственной группой и сохраняет только разрешённые поля. Точность выборки проверяется на повторном event_id до фонового слияния в ClickHouse. Отчёт измеряет время до решения processor, а UserFlux — до получения клиентом итогового ответа. Эти интервалы различаются.
