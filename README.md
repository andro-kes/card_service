# card_service

## План квартала

[Задачи](BACKLOG.md) · [Бизнес-процесс](ARCHITECTURE.md) · [Системная архитектура и ER](SYSTEM_ARCHITECTURE.md) · [Целевой контракт](src/main/java/card/contracts/quarter-api.yaml)

[Исходная схема взаимодействия](src/main/java/card/contracts/diagrams/card-flow-original.png) · [Исходная ER-диаграмма](src/main/java/card/contracts/diagrams/card-er-original.png)

В SO4 путь `POST /cards/` закрепляется за выпуском карты, в SO6 запросы на списание и пополнение переходят на `POST /cards/{id}`. Ниже приведён пример прежнего API этапа S03. Он не проверяет целевой сценарий выпуска.

## Локальный запуск версии S03

Нужны JDK 21 и Maven. Выполняй команды из каталога с `pom.xml` в PowerShell.

### integration

```powershell
mvn compile exec:java "-Dexec.mainClass=card.integration.Main" "-Dexec.args=--server.port=8081"
```

В IntelliJ IDEA запусти `card.integration.Main` с аргументом программы `--server.port=8081`. Для проверки в другом терминале отправь запрос из [контракта integration](src/main/java/card/contracts/integration/api.yaml).

```powershell
$body = @{ client = 'customer-demo'; card_number = '7000000001'; type = 'DEBIT'; amount = 1200 } | ConvertTo-Json
$response = Invoke-WebRequest -UseBasicParsing -Method Post -Uri 'http://localhost:8081/cards/' -ContentType 'application/json' -Body $body
$response.StatusCode
$response.Headers['Location']
$response.Content
```

Ожидается HTTP 202. Проверь, что ответ содержит `PENDING`, а `application_id` совпадает с последней частью пути в `Location`.

### processor

Запусти приложение в отдельном терминале. Maven по умолчанию выбирает `card.processor.Main`.

```powershell
mvn compile exec:java
```

Проверка из другого терминала — `curl.exe http://localhost:8080/internal/accounts/demo`. Остановить каждое приложение можно сочетанием Ctrl+C.

## Где смотреть описание системы

[Бизнес-архитектура](ARCHITECTURE.md) описывает целевое поведение карты, [системная архитектура](SYSTEM_ARCHITECTURE.md) — устройство приложений. Факты об опубликованной версии собраны в разделе «card-service → Текущее состояние» базы знаний Upgrade.
