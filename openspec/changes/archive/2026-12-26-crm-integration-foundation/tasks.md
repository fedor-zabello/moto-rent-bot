# Tasks

## 1. Основа проекта

- [x] 1.1 Сгенерировать Spring Boot-проект (Gradle Kotlin DSL, Kotlin, Java 21, зависимости: web, data-jpa, validation, flyway, postgresql) — проверить: `./gradlew build` проходит на пустом приложении
- [x] 1.2 Настроить `application.yml` (datasource, flyway, `telegram.bot.*`, `crm.*` через переменные окружения) — проверить: приложение стартует и подключается к БД
- [x] 1.3 Добавить `docker-compose.yml` с PostgreSQL — проверить: `docker compose up` поднимает БД, Flyway применяет миграции

## 2. Схема БД

- [x] 2.1 Flyway-миграция таблицы `dialog_states` (`telegram_id`, `state`, `context`, `updated_at`) — проверить: таблица создана, `flyway_schema_history` содержит миграцию
- [x] 2.2 JPA-сущность и репозиторий для `dialog_states` — проверить: тест сохранения/чтения состояния по `telegram_id`

## 3. Telegram-бот и главное меню

- [x] 3.1 Подключить TelegramBots (Long Polling) с обёрткой над входящими обновлениями — проверить: бот отвечает на `/start`
- [x] 3.2 Заглушка главного меню с четырьмя кнопками — проверить: `/start` показывает клавиатуру с 4 кнопками

## 4. FSM диалогов (dialog-state)

- [x] 4.1 Сервис состояния диалога (`get`/`set`/`reset` по `telegram_id`) — проверить: unit-тест переходов состояния
- [x] 4.2 Обработка «Отменить» с возвратом в главное меню — проверить: тест сброса состояния на `MAIN_MENU`
- [x] 4.3 Плановая очистка устаревших состояний — проверить: тест удаления просроченных записей
- [x] 4.4 Валидация callback-запросов по сохранённому состоянию — проверить: тест на устаревший/некорректный callback не роняет обработчик

## 5. CRM-домен (порт и модели)

- [x] 5.1 Интерфейс `RentalProvider` и модели (`Motorcycle`, `Money`, `Availability`, `Customer`, `NewCustomer`, `NewBooking`, `Booking`) — проверить: компиляция и unit-тесты `Money` (BigDecimal, без потери копеек)
- [x] 5.2 Иерархия общих исключений `common.exception` — проверить: классы собраны и импортируются бизнес-слоями

## 6. AllRent-адаптер

- [x] 6.1 `AllRentClient` (WebClient, Bearer-токен, base-url) и DTO — проверить: WireMock-тест `GET /inventory`
- [x] 6.2 Мапперы DTO → доменные модели (цены как BigDecimal, статусы) — проверить: unit-тесты маппинга
- [x] 6.3 `AllRentProvider`: каталог, мотоцикл, доступность, клиент по телефону, создание клиента, создание аренды — проверить: WireMock-тест каждого метода порта

## 7. Выбор провайдера и конфигурация

- [x] 7.1 Конфигурация `crm.provider` и фабрика `RentalProvider` через Spring DI — проверить: тест, что при `crm.provider=allrent` внедряется `AllRentProvider`
- [x] 7.2 Убедиться в отсутствии ветвления по провайдеру в бизнес-слоях — проверить: структурный тест (ArchUnit) запрещает импорты DTO AllRent вне адаптера

## 8. Обработка ошибок

- [x] 8.1 Маппинг кодов AllRent в общие исключения (`TOKEN_*`, `NOT_FOUND`, `INVENTORY_BUSY`, `CONFLICT`, `VALIDATION_FAILED`, `RATE_LIMITED`, сеть/5xx) — проверить: WireMock-тест на каждый код

## 9. Интеграционная проверка

- [x] 9.1 Unit-тесты сервисов с mock-реализацией `RentalProvider` (без DTO AllRent) — проверить: тесты зелёные, сервисы не зависят от адаптера
- [x] 9.2 Полный прогон `./gradlew test` и `openspec validate --strict` — проверить: всё зелёное, валидация проходит

## Workflow follow-up

- Заархивировать изменение после ревью и приёмки.
- [Follow-up] Fail-fast при пустом `crm.allrent.base-url`: сейчас в `CrmConfig` бин `RentalProvider` тихо не создаётся (`@ConditionalOnExpression`), и приложение стартует без CRM-бина. Добавить валидацию конфигурации при старте (например, через `@ConfigurationProperties`-валидацию) — если `crm.provider=allrent`, но `base-url`/`api-token` не заданы, ронять старт или логировать понятную ошибку.
