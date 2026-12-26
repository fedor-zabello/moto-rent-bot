# Tasks

## 1. БД и user-модуль

- [x] 1.1 Добавить Flyway-миграцию `V2__create_users_and_booking_operations.sql` с таблицами `users` (`id UUID`, `telegram_id BIGINT UNIQUE`, `crm_customer_id VARCHAR`, `phone VARCHAR`, `created_at`, `updated_at`) и `booking_operations` (`id UUID`, `telegram_id`, `idempotency_key VARCHAR UNIQUE`, `provider_booking_id VARCHAR`, `status VARCHAR`, `created_at`) и убедиться, что `./gradlew compileKotlin` проходит, а `spring.jpa.hibernate.ddl-auto: validate` не ругается при старте контекста в тесте с Testcontainers
- [x] 1.2 Создать `user/UserEntity` и `user/UserRepository` и убедиться через репозиторный тест на Testcontainers, что запись сохраняется, находится по `telegramId`, а повторная вставка того же `telegram_id` нарушает unique-ограничение
- [x] 1.3 Создать `user/UserService` с методом `resolveCustomer(telegramId, firstName, lastName, phone)`: поиск связи, поиск/создание клиента через `RentalProvider` (`findCustomerByPhone`/`createCustomer`) и сохранение связи, и убедиться юнит-тестом (mock-провайдер), что связь создаётся один раз, а повторный вызов не дублирует клиента

## 2. Сервисы аренды

- [x] 2.1 Реализовать `rental/service/RentalCatalogService` (постраничный список через `RentalProvider.getMotorcycles()` и карточка через `getMotorcycle(id)`, `null` → ошибка «мотоцикл недоступен») и убедиться юнит-тестом, что пагинация корректна, а удалённый id возвращает ошибку
- [x] 2.2 Реализовать `rental/service/RentalCalendarService` (сетка месяца, переключение месяцев, недоступность прошлых дат, «сегодня» через `Clock`, полуоткрытый `[start, end)` и `ChronoUnit.DAYS`) и убедиться юнит-тестом с фиксированным `Clock`, что прошлые даты недоступны, а переключение месяца корректно
- [x] 2.3 Реализовать `rental/service/RentalBookingService` (проверка `getAvailability`, оценка `pricePerDay × суток`, создание `NewBooking` с `pickupTime`/`returnTime` из `RentalProperties` и вызов `createBooking`) и убедиться юнит-тестом, что занятый период отклоняется, а доступный создаёт бронирование и возвращает `number` и итоговую сумму
- [x] 2.4 Реализовать `rental/service/BookingOperationService` на таблице `booking_operations` (детерминированный `idempotencyKey`, `begin` с `INSERT ... ON CONFLICT DO NOTHING`, статусы `IN_PROGRESS`/`DONE`/`FAILED`, отмена) и убедиться интеграционным тестом (Testcontainers), что два подтверждения с одним ключом создают ровно одно бронирование

## 3. Telegram-сценарий аренды

- [x] 3.1 Расширить `BotUpdate` (`firstName`, `lastName`, `contactPhone`) и `TelegramUpdateMapper` (заполнение из `update.message.from` и `update.message.contact`) и убедиться тестом маппера, что имя и контакт извлекаются из сырого `Update`
- [x] 3.2 Ввести `rental/context/RentalContext` (`motorcycleId`, `startDate`, `endDate`, `customerId`, `idempotencyKey`) и сериализацию в/из JSON в `DialogStateService`-контексте и убедиться тестом, что контекст переживает сохранение/чтение
- [x] 3.3 Реализовать inline-клавиатуры каталога (страницы, `SELECT_MOTORCYCLE:<id>`), календаря (дни, `month:<offset>`, сброс) и подтверждения (`CONFIRM_BOOKING:confirm/edit-dates`) и убедиться тестами клавиатур, что callback-данные начинаются с ожидаемого `STATE:`
- [x] 3.4 Добавить сообщения сценария в `telegram/message/Messages` (каталог, карточка, календарь, оценка, подтверждение, контакт, результат, занятость, дубль) и убедиться, что `./gradlew compileKotlin` проходит
- [x] 3.5 Реализовать `RentalScenarioHandler` (каталог → карточка → календарь → даты → оценка → подтверждение → контакт → бронирование → результат) и подключить его к `TelegramUpdateHandler` по состояниям `DialogState` и кнопке `MainMenuKeyboard.RENT`, и убедиться тестами обработчика (mock-сервисы), что полный сценарий проходит, а отмена и устаревший callback сбрасывают состояние

## 4. Интеграционная проверка

- [x] 4.1 Убедиться, что `ArchitectureTest` проходит (rental/telegram/user не зависят от `crm.adapter`, DTO AllRent изолированы) — команда `./gradlew test`
- [x] 4.2 Запустить полный `./gradlew test` и smoke-проверку `CRM_PROVIDER=mock ./gradlew bootRun` — сценарий аренды проходит от каталога до бронирования без реальной CRM

## Workflow follow-up

- Заархивировать изменение после подтверждения реализации и прохождения проверок (`openspec archive`).
