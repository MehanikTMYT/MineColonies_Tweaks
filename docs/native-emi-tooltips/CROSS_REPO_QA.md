# CROSS_REPO_QA: MineColonies EMI Tooltips M2

**IMPLEMENTED / BUILD_PENDING**. Minecraft 26.1.2 · NeoForge 26.1.2.126 · Java 25 · SEMI `1.1.24-semi151a6c88+26.1.2`, [исходники 151a6c8](https://github.com/MehanikTMYT/emi/tree/151a6c8857db9f29f42797fc23d8a0cea9b001c7). Данный эксперимент не изменяет SEMI, M1, основные ветки или механику инструментов.

| Репозиторий | База | Итог |
|---|---|---|
| MineColonies | `port/26.1` @ `0d7c3888a8d2d7e392abe4c2117f0a2b4e81e0ad` | [`feature/dot-emi-tool-tooltip-api` @ `0b0d2d2bbc1a27a07a6441b0a1e52430582bee1b`](https://github.com/MehanikTMYT/MineColonies/tree/0b0d2d2bbc1a27a07a6441b0a1e52430582bee1b) |
| MineColonies Tweaks | M1 @ `71ff5f4948e54482552b7caa568a0c1d49dd828a`, его базовый порт `b6b8cd97127f22468533b3d24bf4a07b07a55573` | [`feature/dot-native-emi-tooltips-v2`](https://github.com/MehanikTMYT/MineColonies_Tweaks/tree/feature/dot-native-emi-tooltips-v2), итоговый SHA — SHA коммита, содержащего этот файл (или `git rev-parse FETCH_HEAD` при получении ветки). |

Проверенные удалённые головы `port/26.1` MineColonies, `port/26.1.2` Tweaks и M1 совпали с таблицей. VPS-снимки не читались; локальный MineColonies может быть новее. Используйте изолированный checkout, а локальные изменения сверяйте отдельно.

## Что реально прошло

| Проверка | Результат |
|---|---|
| MineColonies, `bash scripts/test-tool-tooltip-api.sh` | PASS, Temurin 25.0.5.1+2: 17 проверок провайдеров и 8 геометрии. Ноль/один/несколько поставщиков, точный ID, замена без дублирования, пять повторных регистраций, свежий текст после смены имитации языка, сбой одного поставщика, снимок регистраций и разные размеры/границы. |
| Tweaks, `bash scripts/test-native-emi-tooltips.sh` | PASS, 19 проверок: отсутствие CustomToolType, fallback заголовка/мода, пустой или непереведённый текст, LF/CRLF/CR, длинная кириллическая строка без потери текста, повторный запрос после смены имитации языка и EN/RU. Статически подтверждено отсутствие M1 decorator и общего linkage. |
| Gradle `check` | PASS только в двух отдельных plain-Java проектах, offline, с теми же `gradle/tool-tooltip-check.gradle` и исходниками. Задачи `compileToolTooltipChecks` и `toolTooltipCheck` выполнены, `check` завершился успешно. |
| Сигнатуры, структура | Статически: pinned SEMI предоставляет `WidgetHolder.addText` → `TextWidget`, `TextWidget.getBounds()`, `WidgetHolder.addTooltip`. `RecipeDisplay` выполняет `recipe.addWidgets` **до** условного декорирования. API MineColonies не импортирует Tweaks или EMI. `ToolUsage`, `ToolsAnalyzer` и AI не изменены. |
| Полные сборки обоих проектов | BLOCKED: `./gradlew check build --no-daemon --console=plain` (9.2.1) не скачал дистрибутив: `Network is unreachable`. Доступный локальный Gradle 9.9.4 не разрешил `org.gradle.toolchains.foojay-resolver-convention:1.0.0` в settings. Ни одна попытка не дошла до компиляции модов. Сетевые настройки и wrapper не менялись. |
| Игра, реальный reload, смена языка, масштабирование, загрузка без SEMI/без Tweaks | NOT RUN. Подтверждена изоляция исходного кода; фактическая загрузка и внешний вид требуют приложения. Клиент и сервер не запускались. |

## Совместимость (ожидания по коду, не runtime PASS)

| MineColonies | Tweaks | SEMI | Ожидается |
|---|---|---|---|
| M2 | M2 | pinned, decorators=false | Одна подсказка для зарегистрированного CustomToolType, без дополнительных настроек. |
| M2 | M2 | pinned, decorators=true | Та же подсказка единожды: у M2 нет декоратора. |
| M2 | нет | pinned | Обычная таблица; реестр поставщиков пуст, новый виджет не создаётся. |
| M2 | M2 или нет | нет | Не загружается SEMI-интеграция; остальные функции без изменений. |
| старый (без API) | M2 | pinned | Одно предупреждение об отсутствии API, только исходная таблица; fallback на M1 не активируется. |
| M2 | M1 (вместо M2) | pinned | Сохраняется старый путь M1, который требует decorators=true; API M2 пуст. |
| любой | два Tweaks JAR M1 + M2 | любой | Неподдерживаемая установка одного modId дважды: заменить старый JAR. |

## Порядок на VPS

1. В MineColonies получить ветку и сделать изолированный detached worktree от итогового SHA. Не перезаписывать текущий MineColonies и его JAR. Проверить локальный SEMI API classifier и runtime с точной версией, LDT-порты и зависимости `gradle.properties`. В этой ветке MineColonies pin обновлён на тот же SEMI, который уже требовал Tweaks.
2. В дереве MineColonies:

   ```bash
   git rev-parse HEAD   # 0b0d2d2bbc1a27a07a6441b0a1e52430582bee1b
   java -version
   bash scripts/test-tool-tooltip-api.sh
   ./gradlew clean check build --no-daemon --console=plain
   ```

3. Выбрать абсолютный путь к **основному** JAR, не sources/dev. Проверить `jar tf /absolute/path/minecolonies.jar | grep 'com/minecolonies/api/client/emi/ToolEmiTooltips.class'` и записать SHA-256. В дереве Tweaks:

   ```bash
   git rev-parse HEAD
   bash scripts/test-native-emi-tooltips.sh
   ./gradlew clean check build --no-daemon --console=plain \
     -Pminecolonies_jar=/absolute/path/to/the/new/minecolonies.jar
   ```

   Явный путь защищает от случайного использования старого локального MineColonies JAR. Для Curios сохраняйте прежнее расположение `../../pack-libs` относительно Tweaks; LDT JAR и SEMI API должны быть доступны в `mavenLocal()` этого пользователя. Не меняйте рабочий профиль сборки: проверяйте артефакты и хэши отдельно.
4. После полной сборки и с отдельным разрешением провести [MANUAL_QA_CHECKLIST.md](MANUAL_QA_CHECKLIST.md). Команды выше не запускают клиент.
