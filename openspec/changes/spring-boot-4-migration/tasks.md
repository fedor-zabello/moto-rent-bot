# Tasks

## 1. Подъём версий и диагностика

- [ ] 1.1 Поднять Spring Boot `3.5.16` → `4.2.1` в `build.gradle.kts` и временно подключить `spring-boot-properties-migrator` — проверить: `./gradlew buildEnvironment` резолвит Boot 4.2.1 без ошибок
- [ ] 1.2 Прогнать `./gradlew compileKotlin compileTestKotlin` и собрать список breaking changes (ошибки компилятора + логи `spring-boot-properties-migrator` о переименованных/удалённых свойствах) — проверить: список зафиксирован в комментариях/тикете, ошибки перечислены

## 2. Исправление breaking changes

- [ ] 2.1 Исправить ошибки компиляции основного кода (Hibernate 7 / JSON-стек / WebClient-артефакт / конфиг-свойства) — проверить: `./gradlew compileKotlin` проходит зелёным
- [ ] 2.2 Исправить ошибки компиляции тестов и обновить тестовые зависимости при необходимости (ArchUnit, WireMock, Testcontainers) — проверить: `./gradlew compileTestKotlin` проходит зелёным
- [ ] 2.3 Проверить сохранение контракта: jsonb-маппинг `dialog_states`, DTO-десериализация и WebClient-вызовы не сломаны — проверить: `./gradlew test --tests "com.motorent.telegram.state.DialogStateRepositoryTest" --tests "com.motorent.crm.adapter.allrent.*"` зелёные

## 3. Финальная верификация

- [ ] 3.1 Полный прогон `./gradlew test` — проверить: все 41 тест зелёные, 0 failures/errors
- [ ] 3.2 Убрать `spring-boot-properties-migrator` и прогнать `./gradlew build` — проверить: `BUILD SUCCESSFUL`, в логе нет предупреждений о несуществующих свойствах
- [ ] 3.3 Обновить `docs/initial-spec.md` §2 (`Spring Boot 3.x` → `Spring Boot 4.x`) — проверить: ТЗ актуализировано, расхождений с `build.gradle.kts` нет
- [ ] 3.4 `openspec validate --changes --strict` — проверить: все изменения валидны, 0 failed

## Workflow follow-up

- Заархивировать изменение после ревью и приёмки.
