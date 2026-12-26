# Design

## Context

Проект — небольшой Spring Boot-сервис (Kotlin, Java 21 target, Gradle 9.2.1, Spring Boot `3.5.16`). Стек: Spring MVC + блокирующий WebClient (решение D1 в `crm-integration-foundation`), Spring Data JPA + Hibernate, Flyway, PostgreSQL (jsonb), TelegramBots, тесты на WireMock / ArchUnit / Testcontainers. Миграция чисто инфраструктурная: поведение системы не меняется (см. `proposal.md` — Why).

**Оценка объёма:** кодовая база мала (~30 файлов, в основном DTO/модели/конфиг). Основная работа — механическая: поднять версии, вычистить точечные breaking changes по ошибкам компиляции и прогнать 41 тест. Ожидаемо **небольшой–средний объём (S–M)**, ~1–2 рабочих дня с учётом проверки; основной риск-время уходит на сюрпризы в JSON-стеке, Hibernate 7 и перестановке стартеров.

## Goals / Non-Goals

**Goals:**
- Переехать на актуальную поддерживаемую ветку Spring Boot 4.x (целевая `4.2.1`).
- Сохранить зелёный тестовый набор (41 тест) и прохождение `openspec validate --strict`.
- Сохранить неизменным внешнее поведение (Telegram-сценарии, CRM-порт, FSM).

**Non-Goals:**
- Не менять архитектуру (Ports & Adapters), доменные модели и таблицы БД.
- Не вводить реактивность/асинхронность (остаёмся на MVC + `.block()`).
- Не рефакторить код сверх необходимого для совместимости.

## Decisions

### D1. Целевая версия — Spring Boot `4.2.1`
Актуальный релиз на момент изменения. **Альтернатива:** остаться на 3.5.16 — отклонено (ветка вне OSS-поддержки). **Альтернатива:** 4.0.x — отклонено (устареет сразу, нет смысла целить в не-последний патч).

### D2. Миграция одним изменением, с `spring-boot-properties-migrator`
Поднимаем Boot одной правкой, временно подключаем `spring-boot-properties-migrator` для логов о переименованных/удалённых свойствах, затем убираем. **Альтернатива:** ручной перебор свойств — дольше и легче пропустить.

### D3. Порядок: компиляция → тесты → точечные фиксы
1) bump версий → 2) `compileKotlin`/`compileTestKotlin`, чиним по ошибкам → 3) `./gradlew test` → 4) прогоняем `openspec validate`. Testcontainers-тест репозитория — главный страж Hibernate 7 + jsonb; WireMock-тесты — страж JSON-десериализации и WebClient.

### D4. JSON-стек — остаёмся на Jackson 2, если Boot 4 это позволяет
Наши DTO используют `com.fasterxml.jackson.annotation.*` + `jackson-module-kotlin`. Проверяем, какой JSON-стек является дефолтом в Boot 4 (`com.fasterxml` vs `tools.jackson`); если дефолт сменился — выбираем тот, что требует меньше правок, и явно фиксируем в `build.gradle.kts`. **Альтернатива:** переезд на Jackson 3 — только если вынужден.

### D5. WebClient — оставить в блокирующем режиме
Spring Framework 7 сохраняет WebClient (spring-webflux). Проверяем, в каком стартере он живёт в Boot 4 (возможна перестановка артефактов); сам код адаптера не меняем.

### D6. Hibernate 7 — проверить jsonb-маппинг и `ddl-auto: validate`
Сущность `DialogStateEntity` использует `@JdbcTypeCode(SqlTypes.JSON)` для jsonb. Если в Hibernate 7 API изменился — правим точечно; корректность подтверждает Testcontainers-тест (миграция + save/read по `telegram_id`).

### D7. Kotlin/Gradle-плагин — бамп только при необходимости
Оставляем Kotlin 2.4.20 и Gradle 9.2.1, если Boot 4 / Spring Framework 7 их принимают; повышаем, только если этого требует совместимость плагина Spring Boot.

## Risks / Trade-offs

- [Boot 4 переименовал/удалил используемые свойства `spring.*`] → `spring-boot-properties-migrator` + стартовый лог.
- [Сменился дефолтный JSON-стек] → WireMock-тесты десериализации сразу покажут; фиксируем явно (D4).
- [Hibernate 7 изменил jsonb/validate] → Testcontainers-тест репозитория.
- [Стартер WebClient переехал в другой артефакт] → ошибка компиляции `AllRentClient`; правим зависимость.
- [Тестовые библиотеки несовместимы с новым фреймворком] → бамп ArchUnit/WireMock/Testcontainers.
- [Сюрпризы вне списка] → итеративно по выводу компилятора/тестов; каждый фикс точечный.

## Migration Plan

1. `build.gradle.kts`: Boot `3.5.16` → `4.2.1` (+ временно `spring-boot-properties-migrator`).
2. `./gradlew compileKotlin compileTestKotlin` — правки по ошибкам.
3. `./gradlew test` — правки до зелёного (41 тест).
4. Убрать `spring-boot-properties-migrator`; `./gradlew build`.
5. Обновить `docs/initial-spec.md` §2 (`Spring Boot 3.x` → `4.x`).
6. `openspec validate --changes --strict`.

**Rollback:** если миграция блокируется нерешённым breaking change — откатываем коммит версий, остаёмся на `3.5.16`; деградации данных нет (схема БД не меняется).

## Open Questions

- Точный список свойств, удалённых в Boot 4 для нашего конфига — определяется на шаге 2 через `spring-boot-properties-migrator`; на план не влияет.

## Breaking changes (discovered)

Результат шага 1 (`compileKotlin compileTestKotlin` + резолв зависимостей):

- **Reactor (Spring Framework 7.1.1):** `Mono<T>` теперь объявляет bound `T : Any` → ошибка компиляции в `AllRentClient.block()` (`fun <T> block(mono: Mono<T>)`). Фикс: `<T : Any>`.
- **JSON-стек (D4):** дефолт Boot 4 — Jackson 3 (`tools.jackson:jackson-databind:3.1.9` через `spring-boot-starter-jackson`). Остались на Jackson 3 (меньше правок): DTO по-прежнему используют Jackson 2-аннотации `com.fasterxml.jackson.annotation.*`, совместимые через `jackson-annotations:2.21`; Kotlin-модуль заменён `jackson-module-kotlin` (2.x) → `tools.jackson.module:jackson-module-kotlin` (3.1.9). Контракт подтверждён тестами WireMock (`@JsonProperty`/`@JsonIgnoreProperties` читаются корректно).
- **Hibernate 7.4.18** (было 6.x), **Flyway 12.11.0** (было 11.x), **hibernate-validator 9.1.6**.
- **Flyway auto-config переехала** в отдельный модуль `spring-boot-flyway` (в Boot 4 больше нет в `spring-boot-autoconfigure`) → без него Flyway не запускался, `ddl-auto: validate` падал на `missing table [dialog_states]`. Фикс: добавить `org.springframework.boot:spring-boot-flyway`.
- **Testcontainers 2.0.5:** артефакты переименованы (`postgresql`/`junit-jupiter` → `testcontainers-postgresql`/`testcontainers-junit-jupiter`), класс `org.testcontainers.containers.PostgreSQLContainer` deprecated → заменён на `org.testcontainers.postgresql.PostgreSQLContainer` (не-дженерик).
- **`spring-boot-properties-migrator`** резолвится как `4.2.1`; логи о переименованных/удалённых `spring.*`-свойствах — при старте контекста (см. шаг 2.3/3.1).
