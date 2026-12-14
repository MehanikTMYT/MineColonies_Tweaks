# QA: нативные подсказки SEMI

**IMPLEMENTED / BUILD_PENDING.** База `b6b8cd97127f22468533b3d24bf4a07b07a55573`. Итоговый SHA подтверждается удалённой веткой `feature/dot-native-emi-tooltips` и `git rev-parse HEAD` в полученном checkout.

| Проверка | Результат |
|---|---|
| Java 25, `bash scripts/test-native-emi-tooltips.sh` | PASS: Temurin 25.0.5.1+2, javac `--release 25 -Xlint:all -Werror`, 27 проверок чистой логики. |
| Данные | PASS, автономно: обычный ToolUsage без CustomToolType даёт пустой результат; неизвестный мод → namespace; отсутствующий/непереведённый tooltip скрыт; одна и несколько строк, CR/LF и внутренние пустые строки; ID с вложенным путём; неверные категории/ID не попадают в callback; расчёт ширины области. |
| Ресурсы, дубли, optional wiring | PASS, статически: ключ владельца есть ровно один раз в EN и RU, один декоратор, нет создания категорий/рецептов, нет ссылки из общего entrypoint, старый JEI-миксин не активирован. |
| Сигнатуры SEMI | PASS, сверка исходников: NeoForge discovery `@EmiEntrypoint`, `EmiPlugin.register(EmiRegistry)`, `EmiRegistry.addRecipeDecorator(EmiRecipeDecorator)`, `EmiRecipe.getId()/getCategory()/getDisplayWidth()/getDisplayHeight()`, `EmiRecipeCategory.getId()`, `WidgetHolder.getWidth()/getHeight()/addTooltip(List<ClientTooltipComponent>,int,int,int,int)`. `Font.split` и `ClientTooltipComponent.create` используются и в самом pinned SEMI. Classifier API включает `dev/emi/emi/api/**`. |
| Сигнатуры MineColonies и Tweaks | PASS, сверка исходников: `MineColoniesToolEmiRecipe`, категория и шаблон ID, регистрация `EquipmentTypeEntry`, `CustomToolType.find(Identifier)`, `getName()/getDisplayName()/getTooltip()/getDefaultTooltipTranslationKey()`. Локальный VPS JAR не проверен. |
| `./gradlew build --no-daemon --console=plain` (wrapper 9.2.1) | BLOCKED: получение дистрибутива завершилось `java.net.SocketException: Network is unreachable`. |
| `gradle build --no-daemon --console=plain` (уже доступный 9.9.4) | BLOCKED: не разрешён settings-плагин `org.gradle.toolchains.foojay-resolver-convention:1.0.0`. Ни один запуск не дошёл до компиляции мода. Сеть и репозитории Gradle не менялись. |
| Полный JAR, load без SEMI, рендер, длинные строки при разных UI scale, reload, отсутствие дублей в игре | NOT RUN. Статические и автономные тесты не заменяют эти проверки. Клиент/сервер не запускались. |

Точка приёмки: в производственном SEMI надо включить `dev.show-recipe-decorators`. Это свойство pinned SEMI, а не доказанная ошибка Tweaks. Настройку целевого клиентского профиля не изменяли.
