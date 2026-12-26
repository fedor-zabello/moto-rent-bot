# Proposal

## Why

Backend Telegram-бота мотопроката должен использовать CRM (AllRent) как единственный источник истины по каталогу, тарифам, доступности, клиентам и бронированиям. Чтобы впоследствии можно было заменить CRM-провайдера без изменения бизнес-логики и Telegram-сценариев, с самого начала закладываем порт `RentalProvider` (Ports & Adapters) и первый адаптер — AllRent. Одновременно готовим основу приложения, на которой строятся все дальнейшие сценарии.

## What Changes

- Скелет Spring Boot 3 (Kotlin, Java 21): Spring Web, Spring Data JPA, Spring Validation, Flyway, PostgreSQL.
- Регистрация Telegram-бота (Long Polling) и заглушка главного меню (4 кнопки).
- FSM диалогов: хранение состояния в PostgreSQL, параллельные диалоги, отмена, очистка устаревших состояний.
- Порт `RentalProvider` и доменные модели (`Motorcycle`, `Money`, `Availability`, `Customer`, `Booking`, ...).
- Адаптер `AllRentProvider` на WebClient: каталог (`GET /inventory`), доступность (`GET /availability`), поиск клиента (`GET /customers?phone=`), создание клиента (`POST /customers`), создание аренды (`POST /rents`).
- Выбор провайдера через конфигурацию `crm.provider` и Spring DI — без `if (provider == "allrent")` в бизнес-слоях.
- Общая модель ошибок CRM и преобразование ошибок AllRent в общие исключения (например, `INVENTORY_BUSY` → `BookingConflictException`).
- Тесты: интеграционные тесты адаптера на WireMock, unit-тесты бизнес-сервисов с mock-реализацией порта.

## Capabilities

### New Capabilities

- `crm-integration`: заменяемый порт провайдера аренды (`RentalProvider`), доменные модели, выбор адаптера конфигурацией, преобразование ошибок CRM в общие ошибки, изоляция DTO конкретной CRM внутри адаптера.
- `dialog-state`: конечный автомат диалогов — персистентное состояние в PostgreSQL, параллельные диалоги разных пользователей, отмена, очистка завершённых и устаревших состояний, проверка callback-запросов.

### Modified Capabilities

_Нет — первое изменение в проекте._

## Impact

- **Код**: новые модули `crm/`, `common/`, `telegram/` (скелет), `user/`; миграции Flyway.
- **БД**: таблица `dialog_states`. Таблицы `users` и `booking_operations` будут добавлены в изменении сценария аренды (здесь — только порт и FSM).
- **Конфигурация**: `crm.provider`, `crm.allrent.base-url` / `api-token`, `telegram.bot.token`, таймзона организации (из `GET /ping` → `tenant.timezone`).
- **Зависимости**: Telegram Bots (Java/Kotlin), WebClient (Spring), WireMock (test).
- **Внешняя система**: AllRent API v1 (`https://allrent-crm.ru/api/v1`), Bearer-токен, лимит 120 запросов/мин.
