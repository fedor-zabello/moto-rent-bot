# Proposal

## Why

Spring Boot 3.5 вышел из OSS-поддержки 30.06.2026, а 4.x — актуальная мажорная ветка (сейчас `4.2.1`) с новыми патчами безопасности и исправлениями. Проект сейчас на `3.5.16`; чтобы не застревать на неподдерживаемой ветке и получать обновления, нужно переехать на 4.x.

## What Changes

- Поднять Spring Boot `3.5.16` → `4.2.1` (и зависимые BOM-версии: Spring Framework 7, Hibernate 7, Flyway 11+, Jackson).
- **BREAKING** — адаптировать код под Spring Framework 7 / Jakarta EE 11 (Servlet 6.1): проверить JPA-маппинг `dialog_states` (jsonb через `@JdbcTypeCode(SqlTypes.JSON)`), WebClient-стек, конфиг-свойства.
- **BREAKING** — обновить зависимость `jackson-module-kotlin` / аннотации Jackson под выбранный в Boot 4 JSON-стек.
- **BREAKING** — обновить тестовые зависимости при необходимости (ArchUnit, WireMock, Testcontainers) под новые версии фреймворка.
- Обновить `docs/initial-spec.md` (§2: `Spring Boot 3.x` → `Spring Boot 4.x`) и при необходимости версию Kotlin/Gradle-плагина.
- Перепрогнать весь тестовый набор (41 тест) и `openspec validate`.

## Capabilities

### New Capabilities

_Нет — поведение системы не меняется._

### Modified Capabilities

_Нет — это чистый рефакторинг/апгрейд инфраструктуры, без изменений требований._

> Изменение помечено `skip_specs: true`: поведение бота, CRM-интеграции и FSM диалогов остаётся прежним, поэтому delta-спеки не создаются.

## Impact

- **Код**: правки в местах, затронутых breaking changes (`common/`, `crm/adapter/allrent`, `telegram/state` — в основном точечные, по результатам компиляции).
- **Конфигурация**: возможны переименования/удаления свойств (`spring.*`) — выявляются через `spring-boot-properties-migrator`.
- **Зависимости**: `build.gradle.kts` (Boot 4.2.1, возможно Kotlin/Gradle-плагин, Jackson, тестовые библиотеки).
- **Документация**: `docs/initial-spec.md` (§2).
- **Не затронуто**: архитектура Ports & Adapters, сценарии Telegram, доменные модели, таблицы БД.
