# Tasks

## 1. Реализация мок-провайдера

- [x] 1.1 Создать `crm/adapter/mock/MockRentalProvider.kt` с реализацией всех шести методов `RentalProvider` в памяти и убедиться, что проект компилируется (`./gradlew compileKotlin`)
- [x] 1.2 Задать фиксированный каталог из 3–4 мотоциклов (id, name, pricePerDay, specs) и проверить, что `getMotorcycles()` возвращает его, а `getMotorcycle(id)` находит по id
- [x] 1.3 Реализовать `findCustomerByPhone`/`createCustomer` на in-memory карте со сгенерированными id и проверить, что созданный клиент затем находится по телефону
- [x] 1.4 Реализовать `createBooking` с расчётом итоговой цены из каталога и проверить, что сумма равна `pricePerDay × дней`, статус «не оплачено», номер сгенерирован

## 2. Подключение по конфигурации

- [x] 2.1 Добавить в `CrmConfig` бин `@ConditionalOnExpression("'${crm.provider}' == 'mock'")`, возвращающий `MockRentalProvider`, и проверить через `ApplicationContextRunner`, что при `crm.provider=mock` создаётся бин `MockRentalProvider`
- [x] 2.2 Добавить в `application.yml` комментарий/пример запуска с `CRM_PROVIDER=mock` и проверить, что `CRM_PROVIDER=mock ./gradlew bootRun` стартует без настроек реальной CRM

## 3. Проверка

- [x] 3.1 Добавить `MockRentalProviderTest`, покрывающий каталог, доступность, создание/поиск клиента и расчёт стоимости бронирования, и убедиться, что тесты проходят (`./gradlew test`)
- [x] 3.2 Запустить полный `./gradlew test`, включая `ArchitectureTest`, и убедиться, что правила изоляции адаптеров не нарушены

## Workflow follow-up

- Заархивировать изменение после подтверждения реализации и прохождения проверок.
