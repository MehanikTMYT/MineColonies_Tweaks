# MineColonies Tweaks: подсказки пользовательских инструментов в SEMI

**IMPLEMENTED / BUILD_PENDING**. Целевая среда: Minecraft 26.1.2, NeoForge 26.1.2.126, Java 25 и SEMI `1.1.24-semi151a6c88+26.1.2`, без JEI/JEMI/REI.

| Проект | Проверенный снимок |
|---|---|
| MineColonies Tweaks | [`port/26.1.2`, `b6b8cd97127f22468533b3d24bf4a07b07a55573`](https://github.com/MehanikTMYT/MineColonies_Tweaks/tree/b6b8cd97127f22468533b3d24bf4a07b07a55573) |
| MineColonies | [`port/26.1`, `0d7c3888a8d2d7e392abe4c2117f0a2b4e81e0ad`](https://github.com/MehanikTMYT/MineColonies/tree/0d7c3888a8d2d7e392abe4c2117f0a2b4e81e0ad) |
| SEMI | [`151a6c8857db9f29f42797fc23d8a0cea9b001c7`](https://github.com/MehanikTMYT/emi/tree/151a6c8857db9f29f42797fc23d8a0cea9b001c7) |

Рабочая ветка Tweaks совпала с заданным SHA. LICENSE Tweaks — GPL-3.0, не изменён; отдельного CONTRIBUTING в дереве Tweaks нет. Используются публичные API и зарегистрированные данные; сторонние файлы и ассеты не перенесены. Локальные VPS-снимки и JAR не читались: их API может отличаться. В контрольных репозиториях: MineColonies — GPL-3.0 и CONTRIBUTING.md, SEMI — MIT и CONTRIBUTING.md. Инструкции контрибьютора там проверены для контекста; коммит не отправлялся в эти проекты. Подвижные ветки SEMI не подменяют зафиксированный API.

## Что делал отключённый код

`src/disabled/.../ToolRecipeCategoryMixin.java` дополнял JEI-метод `draw(ToolUsage, ...)`. Он находил `CustomToolType` по `recipe.tool()`. На наведении на подпись слева текст содержал название, переведённое описание (если вместо ключа реально подставился текст) и имя мода либо namespace. Миксин вычислял область над заголовком и вручную рисовал подсказку. В SEMI MineColonies уже отображает таблицу обычных и зачарованных инструментов по уровням здания и название типа. Метаданные при наведении на название и перенос строк из описания отсутствовали. Строки со стандартными инструментами и их подсказки в слотах не нужно заменять.

`CustomToolType.init()` читает `config/minecolonies_tweaks-custom_tools.json` и публикует событие регистрации; индекс типов ключуется по Identifier. `ConfigToolType` поддерживает `translationKey` и `tooltipKey` (по умолчанию ключ названия + `.desc`). `MineColoniesTweaks.onRegister` создаёт `EquipmentTypeEntry` с тем же ID и названием. `ToolsAnalyzer` проходит этот реестр и создаёт `ToolUsage` из подходящих предметов. Если тип зарегистрирован, но подходящих предметов нет, исходная карточка может отсутствовать: декоратор не создаёт искусственную запись и не меняет анализатор, AI или уровни.

## Изменение

`MineColoniesTweaksEmiPlugin` регистрирует ровно один нативный `EmiRecipeDecorator`. Применяется только к существующему `MineColoniesToolEmiRecipe` в категории `minecolonies:tools` и к существующему `CustomToolType`. `ToolTooltipData` разбирает стабильный ID карточки, выбирает имя источника, разбивает описания и ограничивает область наведения. Термины/описания берутся из текущего языка; отсутствующий перевод описания не выдаёт сырой ключ. Название в подсказке имеет запасной вариант (ID типа), источник — namespace при отсутствии мода. Переносы LF/CRLF/CR и пустые внутренние строки сохраняются; длинные строки переносятся по ширине окна. Новая строка источника локализована EN/RU. Как в старом миксине, описание выводится как обычный текст, без переноса индивидуального форматирования составных компонентов.

Используется уже объявленная `compileOnly` зависимость от EMI API. Класс под `core/client/emi` ищет и создаёт только SEMI через `@EmiEntrypoint`; новый обязательный мод, связка из общей инициализации и новый миксин не добавлены. Старый JEI-миксин остаётся отключённым. Ни MineColonies, ни SEMI не требуют патча для этого способа; контракт и вариант будущего расширения вынесены в [UPSTREAM_CONTRACT.md](UPSTREAM_CONTRACT.md).

## Включение на клиенте

**В обычном клиенте pinned SEMI декораторы выключены по умолчанию.** Включите настройку **Show Recipe Decorators** или установите свойство `show-recipe-decorators: true;` в существующей секции `#dev` активного `emi.css` (обычно `config/emi.css`, при включённом глобальном конфиге — в глобальном `emi.css`). Сам мод настройку не переписывает и не включает Dev Mode. Это выключатель для всех декораторов SEMI. Наводить курсор нужно на название типа слева в карточке, а не на предмет в слоте.

Для стандартной конфигурации сборки можно распространить значение через `defaultconfigs/emi.css` в корне профиля. SEMI читает такой файл при отсутствии активного пользовательского конфига; уже созданный профиль потребует изменения его активных настроек. Содержимое клиентской сборки в этом коммите не изменено.

## Сборка на VPS

Из текущего checkout Tweaks на VPS. Сохраните исходную глубину и имя соседних каталогов: `../../MineColonies` и `../../pack-libs` должны указывать на свои локальные файлы. Нужны Java 25, локальный MineColonies JAR, LDT-зависимости из `gradle.properties`, локальный SEMI API с classifier `api` и Curios JAR. Сохраните SHA точных JAR к отчёту: публичный снимок не гарантирует идентичный локальный API.

```bash
git fetch origin refs/heads/feature/dot-native-emi-tooltips
git worktree add --detach ../MineColonies_Tweaks-dot-qa FETCH_HEAD
cd ../MineColonies_Tweaks-dot-qa
git log -1 --format='%H%n%P'
java -version
mc_version=$(sed -n 's/^minecolonies_version=//p' gradle.properties)
emi_version=$(sed -n 's/^emi_version=//p' gradle.properties)
test -s "../../MineColonies/build/libs/minecolonies-${mc_version}.jar" || exit 1
test -s "../../pack-libs/curios-neoforge-15.0.0+26.1.2.jar" || exit 1
test -s "$HOME/.m2/repository/dev/emi/emi-neoforge/${emi_version}/emi-neoforge-${emi_version}-api.jar" || exit 1
bash scripts/test-native-emi-tooltips.sh
./gradlew clean build --no-daemon --console=plain
```

Если VPS использует особый `mavenLocal()` путь, проверьте тот же API-артефакт в фактическом каталоге вместо стандартного `~/.m2`. После сборки проверьте основной JAR через `jar tf`: два новых класса и вложенный record, новые лейблы, отсутствие старого JEI-миксина. Запишите SHA-256 основного JAR. Команды не запускают клиент.
