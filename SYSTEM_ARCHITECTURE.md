# Системная архитектура карточного сервиса

## Что уже работает

В [основном Maven-проекте](pom.xml) одна точка входа — [card.processor.Main](src/main/java/card/processor/Main.java). Spring сканирует пакет `card.processor` и его подпакеты. После запуска доступно чтение демосчёта. Денежные операции можно вызвать из Java через `Card` и `Account`.

В [опубликованной версии после S02](https://github.com/andro-kes/card_service/tree/dd75ff8c62bcaeae5c635353c85aaa90eb60f39a) уже есть GET счёта. В ней `TransactionType` и `RandomUtil` лежат в `card.processor.enums` и `card.processor.utils`. Ниже показана структура ветки `SO3`, где эти классы перенесены в `card.library` и добавлен контроллер заявок.

| Сценарий | Как проверить сейчас | Что получится |
|---|---|---|
| Чтение счёта | Запустить `card.processor.Main` и вызвать `GET /internal/accounts/demo` | HTTP 200 и состояние одного демосчёта |
| Приём заявки | Вызвать `ApplicationController.createTransaction` с `TransactionDTO` | Ответ 202 и JSON транзакции в памяти. Счёт не изменится |
| Списание или пополнение | Вызвать `Card.processTransaction` на созданной в тесте карте | Изменится состояние её собственного счёта, если операция разрешена |

Пакет `card.integration` находится за пределами сканирования `Main`. Отдельного приложения для него пока нет. Поэтому `POST /cards/` на запущенном `processor` возвращает 404. Контроллеры заявок и счёта пока работают независимо.

## HTTP и DTO

### Чтение счёта

[AccountQueryController](src/main/java/card/processor/api/AccountQueryController.java) получает бин `Account` через конструктор. [DemoAccountConfig](src/main/java/card/processor/config/DemoAccountConfig.java) создаёт его с остатком 0 ₽ и лимитом 10 000 ₽. Для `GET /internal/accounts/{id}` контроллер принимает `id`, но пока всегда читает этот экземпляр. Даже для неизвестного идентификатора ответ будет тем же.

```http
GET /internal/accounts/demo
```

```json
{"balance":0,"creditLimit":10000,"accountMode":"DEBIT"}
```

[GetAccountInfoResponseDTO](src/main/java/card/processor/dto/GetAccountInfoResponseDTO.java) — класс с цепочкой сеттеров. Контроллер заполняет его при каждом чтении. Сама доменная модель остаётся внутри `processor`.

| Значение из `Account` | Поле Java и тип | Поле JSON |
|---|---|---|
| `getBalance()` | `BigDecimal balance` | `balance` |
| `getLimit()` | `BigDecimal limit` | `creditLimit` |
| `getMode().name()` через `setAccountMode` | `String mode` | `accountMode` |

Доступную сумму вычисляет `Account.getCommonBalance()` как `balance + limit`. В HTTP-ответ она не входит. Схема `Balance` в [OpenAPI процессора](src/main/java/card/contracts/processor/api.yaml) совпадает с DTO по набору полей. Примеры с `available` устарели, а ответ 404 потребует поиска счёта по ID.

### Регистрация заявки

[ApplicationController](src/main/java/card/integration/api/ApplicationController.java) объявляет один маршрут для обоих видов операции. Формат запроса и ответа описан в [OpenAPI integration](src/main/java/card/contracts/integration/api.yaml).

```http
POST /cards/
Content-Type: application/json

{"client":"customer-demo","card_number":"7000000001","type":"DEBIT","amount":1200.00}
```

Оба DTO в `card.integration.api.dto` — Java-записи (`record`). Имена `card_number` и `application_id` задаёт `@JsonProperty`.

| DTO | Поле Java и тип | Поле JSON | Назначение |
|---|---|---|---|
| [TransactionDTO](src/main/java/card/integration/api/dto/TransactionDTO.java) | `String client` | `client` | Идентификатор клиента |
| `TransactionDTO` | `String cardNumber` | `card_number` | Номер карты |
| `TransactionDTO` | `TransactionType type` | `type` | `DEBIT` для списания, `CREDIT` для пополнения |
| `TransactionDTO` | `BigDecimal amount` | `amount` | Число в рублях |
| [CreateTransactionResponseDTO](src/main/java/card/integration/api/dto/CreateTransactionResponseDTO.java) | `String applicationId` | `application_id` | Сгенерированный ID заявки |
| `CreateTransactionResponseDTO` | `String status` | `status` | При приёме заявки всегда `PENDING` |

Контроллер генерирует ID через `RandomUtil.generateApplicationId()`, сериализует входной DTO через `JsonMapper` и сохраняет JSON по этому ID в `Storage.storage`. В ответе ID совпадает с последней частью пути в `Location`.

```http
HTTP/1.1 202 Accepted
Location: /applications/012345678

{"application_id":"012345678","status":"PENDING"}
```

В `HashMap<String, String>` хранится только тело транзакции. Статус формируется при ответе. Чтения по `Location`, проверки обязательности отдельных полей, защиты от повторного POST и отправки в Kafka пока нет. При перезапуске данные теряются.

### Как трактовать DEBIT и CREDIT

`TransactionType` задаёт направление движения денег. `AccountMode` показывает состояние счёта после операции. Например, на активной карте с нулевым остатком и лимитом 10 000 ₽ списание `DEBIT` на 1 200 ₽ даст остаток −1 200 ₽ и режим `CREDIT`. После пополнения `CREDIT` на 1 200 ₽ остаток снова составит 0 ₽, а режим сменится на `DEBIT`.

## Где искать код

Пути в таблицах указаны относительно `src/main/java/card/<пакет>/`. Строки «Код» описывают существующие файлы. Для будущих компонентов указан этап по [учебному бэклогу](BACKLOG.md). В целевой системе три приложения — `integration`, `processor` и `accountant`. Сейчас все Java-классы собирает один `pom.xml`.

### library — общие типы и утилиты

| Этап | Файл | Назначение |
|---|---|---|
| Код | `enums/TransactionType.java` | Общий тип операции для `TransactionDTO`, `Card` и `Account` |
| Код | `utils/RandomUtil.java` | Генерирует номер карты при создании `Card` и ID заявки при вызове `ApplicationController` |

### integration — от HTTP до заявки

| Этап | Файл или пакет | Назначение |
|---|---|---|
| Код | `api/ApplicationController.java` | Принимает `TransactionDTO`, сохраняет JSON, возвращает `CreateTransactionResponseDTO` и `Location` |
| Код | `api/dto/TransactionDTO.java`, `api/dto/CreateTransactionResponseDTO.java` | Входное тело операции и ответ о приёме заявки |
| Код | `api/Storage.java` | Временное хранилище JSON по ID заявки |
| S04 | `application/ApplicationService.java`, `persistence/` | Заменяют запись в память. Сервис сохраняет заявку и исходящую команду в одной транзакции PostgreSQL, проверяет повтор запроса |
| S06 | `messaging/OutboxPublisher.java`, `messaging/ResultListener.java` | Издатель отправляет команды. Слушатель в группе `integration-results-v1` обновляет заявку по результату и пропускает начисления без заявки |
| S07 | `api/AccountQueryController.java`, `client/ProcessorClient.java`, `client/AccountantClient.java` | Читают счёт из `processor` и выписку из `accountant` по HTTP. В C02 добавится чтение графика |

### processor — счёт, операции и начисления

**Прикладные сервисы.** Сейчас в `processor` нет классов с `@Service`. Планируются два сервиса внутри одного приложения. В S05 `OperationService` будет проводить списания и пополнения, а в C03 `AccrualService` будет начислять проценты за закрытые дни.

| Этап | Файл или пакет | Назначение |
|---|---|---|
| Код | `Main.java`, `config/DemoAccountConfig.java` | Запуск Spring Boot и создание демосчёта в памяти |
| Код | `api/AccountQueryController.java` | Читает текущий счёт, собирает ответ для внутреннего GET |
| Код | `dto/GetAccountInfoResponseDTO.java` | Представление счёта для HTTP с остатком, лимитом и режимом |
| Код | `domain/Card.java` | Создаёт собственный счёт с нулевым остатком, хранит номер в `accountNumber` и статус карты. При `BLOCKED` блокирует и списание, и пополнение |
| Код | `domain/Account.java` | Проверяет исходные значения, применяет списание или пополнение, пересчитывает режим, возвращает решение |
| Код | `enums/AccountMode.java`, `enums/CardStatus.java`, `enums/PurchaseDecision.java` | Режим счёта, статус карты и решение по операции |
| S05 | `application/OperationService.java` | В одной транзакции проверяет повтор по `commandId`, блокирует строку счёта, проверяет связь с картой, вызывает доменную операцию и записывает решение, изменение счёта и событие в outbox |
| S05 | `persistence/` | Сущности и репозитории PostgreSQL. Внутренний GET читает из БД тот же счёт, по которому проведена операция |
| S06 | `messaging/CommandListener.java`, `messaging/OutboxPublisher.java` | Слушатель группы `processor-commands-v1` передаёт команду в `OperationService`. Издатель отправляет зафиксированные события |
| C02 | `credit/CreditTerms.java`, `credit/InterestCalculator.java`, `credit/ScheduleCalculator.java` | Условия тарифа и расчёты процентов и графика по суммам и датам. Проверяются без Spring и БД |
| C03 | `credit/InterestJob.java`, `credit/AccrualService.java` | Планировщик запускает закрытие дней. Сервис под блокировкой счёта закрывает пропущенные дни по порядку, фиксирует начисления и события. Тот же расчёт нужен перед следующей операцией после простоя |

**Почему у списания и пополнения общий сервис.** Обе команды требуют одинаковой защиты от повторов, блокировки счёта и фиксации результата. Различие уже выражено в [Account.update](src/main/java/card/processor/domain/Account.java). Он выбирает `debit` или `credit` по `TransactionType`. Чтение счёта идёт отдельно через `AccountQueryController` и не запускает денежную операцию.

**Что проверяет доменная модель.** Конструктор `Account` отклоняет `null` и отрицательные значения для `balance` и `limit`. После списания баланс может опуститься до `−limit` включительно. Если денег с учётом лимита не хватает, метод возвращает `DECLINED` и сохраняет остаток. При успехе он возвращает `POSTED`. Сумма операции должна быть положительной.

**Что потребуется для S05.** Сейчас [Card.processTransaction](src/main/java/card/processor/domain/Card.java) возвращает `void`, пропускает вызов при блокировке карты и игнорирует решение `Account.update`. Чтобы записать результат команды, `OperationService` понадобится явное решение и причина отказа. Для чтения из БД понадобится также способ восстановить уже проведённый отрицательный остаток.

### accountant — выписка по событиям

Пока есть только [контракт HTTP](src/main/java/card/contracts/accountant/api.yaml) и [примеры событий](src/main/java/card/contracts/accountant/kafka.yaml). Реализация запланирована в S07.

| Этап | Файл или пакет | Назначение |
|---|---|---|
| S07 | `messaging/OperationListener.java`, `history/HistoryService.java` | Группа `accountant-history-v1` получает результат. Сервис сохраняет снимок и исходное время операции один раз на `eventId` |
| S07 | `history/HistoryEntry.java`, `history/HistoryRepository.java` | Строка выписки и выборка по `accountId` с пагинацией в порядке убывания `sequence` |
| S07 | `api/HistoryController.java` | Внутренний GET выписки для `integration`. При отсутствии операций возвращает пустой список |

## Как заявка дойдёт до выписки

1. **S04.** `integration` сохраняет заявку со статусом `PENDING` и команду в таблице исходящих сообщений (outbox). Ответ 202 отправляется после фиксации обеих записей.
2. **S05.** `processor` проводит команду в PostgreSQL. На этом этапе сервис можно вызвать напрямую из интеграционного теста. Две одновременные покупки по 80 ₽ при остатке 100 ₽ и нулевом лимите должны дать одно списание, один отказ и остаток 20 ₽.
3. **S06.** Kafka связывает приложения. Команда идёт в `card.commands.v1`, результат — в `card.operations.v1`. По событию `integration` меняет статус заявки на `POSTED` или `DECLINED`. Клиент сможет прочитать статус по `Location`.
4. **S07.** `accountant` независимо получает то же событие и добавляет строку выписки. Для чтения счёта `integration` обращается к `processor`, для чтения выписки — к `accountant`. Статус заявки может обновиться раньше выписки.

### Что остаётся согласовать

- **Повтор POST в S04.** В `TransactionDTO` нет ключа повтора. `application_id` генерируется после получения запроса. Для защиты от повторов нужно определить, как клиент передаст стабильный ключ. Два одинаковых набора полей могут означать две самостоятельные покупки.
- **Команда для процессора.** В [примере integration](src/main/java/card/contracts/integration/kafka_examples/transaction.json) поля транзакции вложены в `data`, рядом идут `application_id` и `application_date`. В [проекте контракта processor](src/main/java/card/contracts/processor/kafka.yaml) команда плоская, с `commandId`, `applicationId`, `operationKey` и типом `PurchaseRequested` или `DepositRequested`. До записи команды в outbox нужно согласовать единый формат, источник идентификатора клиента и соответствие типов операций.
- **Маршруты HTTP.** В [бизнес-описании](ARCHITECTURE.md) и задачах S01–S03 остались ранние варианты HTTP API. Для проверки реализованных методов используй маршруты и DTO из раздела «HTTP и DTO». Обработчика `GET /applications/{id}` в коде пока нет.

## Что хранится в PostgreSQL

Это план хранения для этапов S04–C03. В одном локальном экземпляре PostgreSQL у каждого приложения будет своя схема и своя история миграций Flyway. Между схемами передаются идентификаторы. Чтение чужих таблиц для обработки операции не требуется.

| Схема | Таблицы | Ключи и смысл данных |
|---|---|---|
| integration | `applications`, `outbox_messages`, `processed_messages` | Заявка содержит параметры, статус и снимок результата. Уникальны пара (customer_id, request_key), ID сообщения outbox и ID принятого результата в группе |
| processor | `customers`, `accounts`, `cards`, `operations` | У счёта есть balance, credit_limit, interest_due, last_sequence. У карты — статус и уникальный account_id. Решение хранит сумму заявки, фактическое движение, причину отказа и снимок после операции. Для команд уникален command_id |
| processor | `credit_terms`, `repayment_schedules`, `installments`, `interest_accruals` | Версия условий, версии графика по счёту, строки платежей и начисление за день. Уникальная пара (account_id, accrual_date) исключает повтор процентов |
| processor | `outbox_messages`, `processed_messages` | Событие с неизменяемым eventId и маркер принятой команды. Маркер, решение и outbox фиксируются вместе |
| accountant | `history_entries` | Уникальный event_id самой строки служит маркером обработки для единственной группы модуля. Хранятся operation_id, account_id, sequence, тип, причина, суммы движения и остатки. Отдельная таблица маркеров здесь избыточна |

В каждом outbox хранятся ID сообщения, ключ Kafka (номер карты для команды, `accountId` для события), порядок отправки, JSON и время публикации. Для учебного запуска достаточно одного издателя на приложение. Он отмечает запись опубликованной после подтверждения Kafka. Подписчик подтверждает смещение после фиксации своей транзакции. Идентификатор повторной отправки сохраняется.

## Проверки целевой системы

| Правило из ARCHITECTURE.md | Где реализовать | Слабое место и проверка для первой версии |
|---|---|---|
| Покупка разрешена до границы лимита включительно | processor → Account, OperationService | Две покупки могут прочитать один остаток. Проверять лимит после блокировки строки счёта. При доступных 100 ₽ две разные покупки по 80 ₽ дают одно списание и один отказ |
| Проценты учитываются отдельно, пополнение сначала погашает проценты | processor → Account, accountant → HistoryEntry | В таблице бизнес-правил выражение «лимит − долг» допускает два толкования. Использовать **основной долг**. При балансе −200 ₽, процентах 5 ₽ и лимите 500 ₽ доступно 300 ₽. Пополнение 3 ₽ оставляет баланс −200 ₽, проценты 2 ₽ и доступные 300 ₽ |
| Выписка различает списание, проценты и отказ | processor → исходящее событие, accountant → HistoryService | Одного amount недостаточно для сверки. Передавать сумму запроса, изменение баланса, изменение процентов и оба остатка после операции. Для пополнения из примера изменения равны 0 ₽ и −3 ₽. У отказа оба изменения нулевые |
| Начисление за закрытый день и восстановление после простоя | processor → InterestJob, AccrualService | Текущий минус может отличаться от долга на конец пропущенного дня. Предлагаемый вариант для учебного проекта — закрывать пропущенные дни перед следующей денежной операцией под блокировкой счёта. Хранить в accounts дату последнего закрытого дня, в том числе при нулевых процентах. Проверить полное погашение после простоя, если накануне был долг |
| График перестраивается при изменении долга | processor → ScheduleCalculator, CreditTerms | В бизнес-файле открыты ставка, граница дня, округление и формула платежей. До их выбора итоговые суммы графика нельзя принять по тесту. Зафиксировать один учебный тариф и пример с ожидаемыми датами и суммами, включая последний платёж с копеечным остатком |
| Повтор запроса и доставка команды дают единственное списание | integration → ApplicationService, processor → OperationService, accountant → HistoryService | Проверки «уже существует» недостаточно при одновременной записи. Нужны уникальные ключи в БД и обработка конфликта. Повтор POST с тем же ключом и теми же параметрами даёт прежний ID заявки. Повтор команды и повтор результата дают одно движение и одну строку истории |
| Каждая принятая заявка должна получить итог | integration → ApplicationController, processor → CommandListener | Контракт требует порядковый номер по счёту даже при отказе. Для отсутствующего счёта его негде выделить. Простое решение для демо — настроить в `integration` номер одной демо-карты, связанной со счётом в `processor`, и возвращать HTTP 404 для неизвестной карты до регистрации заявки. Проверить отсутствие заявки в PENDING после такого запроса |
| Фронт видит статус и независимо обновляемую выписку | integration → ResultListener, accountant → HistoryController | POSTED может появиться раньше строки истории. При остановленном accountant покупка завершается, GET истории при недоступности сервиса возвращает 503. После запуска в истории появляется ровно одна запись |

## Как проверять

- **Сейчас.** Java 21, `mvn test` и [AccountTest](src/test/java/card/processor/AccountTest.java) на JUnit Jupiter. Два теста проверяют отказ при создании счёта с отрицательным балансом и доступную сумму после списания. Для ручной проверки HTTP запусти `mvn compile exec:java` и выполни `curl.exe http://localhost:8080/internal/accounts/demo`.
- **S04–S07.** На локальном стенде с PostgreSQL и Kafka проверить откат при сбое между записями, конкуренцию команд, повтор доставки и независимость двух групп потребителей.
- **C01–C03.** Сначала зафиксировать учебный тариф и числовой пример. Проверить калькуляторы на этом примере и закрытие пропущенных дней с управляемым `Clock`.
- **T01–T02.** Внешние Java-тесты в `qa-tests/` запускаются через `mvn verify` из своего каталога. Каждый сценарий начинает с известных остатков, обращается к публичному API и сохраняет ID заявки при ошибке.
- **G01–G02, E01–E02.** В отдельном репозитории UserFlux проверить HTTP-сценарий через `httptest`, затем измерить время приёма и проведения заявок под ограниченной нагрузкой. Сопоставить результаты с JFR процессора и проверить восстановление выписки после остановки и запуска `accountant`.
