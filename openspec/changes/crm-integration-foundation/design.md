# Design

## Context

Зелёный проект: чистый OpenSpec-репозиторий, кода ещё нет. Мотивация — в `proposal.md`. Ключевое внешнее ограничение — контракт AllRent API v1 (`https://allrent-crm.ru/api/v1`, Bearer-токен, лимит 120 req/min), изученный по `openapi.json`. Решения ниже фиксируют, как порт `RentalProvider` ложится на реальный API. Исходное ТЗ — `docs/initial-spec.md` (v1.2), уже приведённое в соответствие с контрактом AllRent.

## Goals / Non-Goals

**Goals:**
- Заменить CRM-провайдера, меняя только адаптер и конфигурацию.
- Реализовать порт `RentalProvider` и AllRent-адаптер, покрытые тестами без реальной CRM.
- Заложить FSM-состояние диалогов в PostgreSQL.

**Non-Goals:**
- Не реализуем здесь сценарий аренды, партнёрские заявки, юр.инфо и контакты (отдельные изменения).
- Не делаем таблицы `users` и `booking_operations` (нужны сценарию аренды).
- Не загружаем фото через API (AllRent это не поддерживает).

## Decisions

### D1. Стек: Spring MVC + WebClient (блокирующий), без WebFlux/корутин
Spring Data JPA блокирующий, поэтому берём Spring MVC, а WebClient в адаптере используем с `.block()`.
**Альтернативы:** WebFlux (полный реактивный — избыточно для MVP), корутины (доп. плагин и модель исполнения). Выбран MVC как простейший согласованный вариант.

### D2. Один Gradle-модуль, пакеты = модули
Структуру пакетов из ТЗ §8 кладём под `src/main/kotlin`, без мультимодульности (требование «не усложнять MVP»).

### D3. Порт `RentalProvider` (синхронный) и маппинг на AllRent
Методы порта и реальные эндпоинты:

| Метод порта | AllRent |
|---|---|
| `getMotorcycles()` | `GET /inventory?status=available` |
| `getMotorcycle(id)` | `GET /inventory/{id}` |
| `getAvailability(id, start, end)` | `GET /availability?item_id=&start=&end=` |
| `findCustomerByPhone(phone)` | `GET /customers?phone=` |
| `createCustomer(...)` | `POST /customers` (`last_name`, `first_name`, `phone`) |
| `createBooking(...)` | `POST /rents` (`customer_id`, `start`, `end`, `items`) |

См. ТЗ §7.1: в порте нет `getDailyRate`/`calculatePrice` — у AllRent нет эндпоинта расчёта цены. Тариф за сутки берётся из `inventory.price_per_day`, итоговая сумма — из ответа `POST /rents` (`total_price`, считает CRM с учётом тарифа и скидки клиента).

### D4. Бронирование = неоплаченная аренда (ТЗ §3.4, §7.4)
`POST /rents` создаёт аренду сразу (`status: active`, `payment_status: pending`) и блокирует даты. Подтверждение брони = создание аренды. Повторная проверка доступности перед созданием не нужна: при занятости API возвращает 409 `INVENTORY_BUSY` → `BookingConflictException`.

### D5. Деньги как десятичные, одна валюта
Все денежные поля — `BigDecimal` (AllRent отдаёт строки с копейками `"500.00"`), без float. Валюта — RUB, не конфигурируется в MVP.

### D6. Таймзона — из `GET /ping`
`GET /ping` возвращает `tenant.timezone`. Используем её как таймзону организации для календаря и «сегодня»; храним как настройку, полученную при инициализации адаптера.

### D7. Ссылка на бронирование: хранить `id`, показывать `number`
У аренды есть внутренний `id` (для `/rents/{id}`) и `number` (видимый, может быть с префиксом `A-81`). Адаптер возвращает оба; показ пользователю — `number`, идентификатор провайдера — `id`.

### D8. Модель `Motorcycle` без фото (ТЗ §3.2)
AllRent не отдаёт фото (`photo: null`, «Фото через API пока не загружается»). В модели фото нет; карточка/каталог показывают название, описание, характеристики, цену.

### D9. Общая модель ошибок и маппинг
Адаптер преобразует коды AllRent в общие исключения (`common.exception`):

| AllRent | Общее исключение |
|---|---|
| `TOKEN_*`, `ACCESS_DENIED` | `CrmAuthException` |
| `NOT_FOUND` | `NotFoundException` |
| `INVENTORY_BUSY` | `BookingConflictException` |
| `CONFLICT` | `CrmConflictException` |
| `VALIDATION_FAILED` | `ValidationException` |
| `RATE_LIMITED` (429) | `RateLimitException` (с `Retry-After`) |
| сеть/5xx | `ExternalServiceException` |

Telegram-слой не знает HTTP-кодов CRM — только общие исключения.

### D10. Выбор провайдера через конфигурацию и Spring DI
`crm.provider: allrent` → фабричный `@Configuration`, регистрирующая `RentalProvider` по значению. Будущие адаптеры подключаются тем же механизмом. Никаких `if (provider == "allrent")` в бизнес-слоях.

### D11. AllRent-адаптер на WebClient
Bearer-токен из `crm.allrent.api-token`, base-url из `crm.allrent.base-url`. Лимит 120 req/min: ретраев в MVP нет, `429` пробрасывается как `RateLimitException` с понятным сообщением.

### D12. FSM-состояние в таблице `dialog_states`
`(telegram_id PK, state VARCHAR, context JSONB, updated_at)`. Очистка устаревших состояний — отложенной задачей (scheduled). Callback-запросы валидируются по сохранённому состоянию.

### D13. Telegram-библиотека — TelegramBots
`org.telegram:telegrambots`, Long Polling. Обёртка за интерфейсом обновлений, чтобы в будущем перейти на Webhook без переписывания обработчиков.

## Risks / Trade-offs

- [Реальные поля AllRent могут отличаться от примеров в доках] → интеграционные тесты на WireMock фиксируют ожидаемый контракт; перед релизом — ручной smoke-тест на тестовой записи (не в CI).
- [Оценка цены ≠ финальная сумма] → в этом изменении цены нет; в сценарии аренды показываем оценку `price_per_day × ночей`, финальную берём из `POST /rents`.
- [Нет фото в CRM] → в MVP карточка без фото; вернуться, если появится вебхук/иной источник.
- [Лимит 120 req/min] → пагинация каталога и краткосрочный кеш в следующих изменениях; ошибка лимита обрабатывается понятно.
- [Блокирующий WebClient на потоке JPA] → приемлемо для MVP-нагрузки; при росте — отдельный пул/переход на асинхронность.
