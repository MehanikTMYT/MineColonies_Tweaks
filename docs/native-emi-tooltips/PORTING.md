# MineColonies Tweaks: подсказки M2 без настройки разработчика

Используется публичный API `com.minecolonies.api.client.emi.ToolEmiTooltips` из [парной ветки MineColonies](https://github.com/MehanikTMYT/MineColonies/tree/0b0d2d2bbc1a27a07a6441b0a1e52430582bee1b). Tweaks использует прежний SEMI entrypoint только для регистрации поставщика по постоянному ID `minecolonies_tweaks:custom_tool_details`. Сам tooltip создаёт владелец экрана MineColonies. M2 не содержит декоратора, координат, размеров карточки, разбора synthetic ID и переключателя `dev.show-recipe-decorators`. Не добавляет рецепты, категории, моды или миксины.

Поставщик получает точный ID экипировки, ищет `CustomToolType` и возвращает заголовок, строки переведённого описания и локализованное имя мода. Если исходный мод отсутствует, отображается namespace. Без зарегистрированного пользовательского типа ничего не добавляется. Название и описание вычисляются при открытии виджетов. При отсутствующем переводе заголовка используется ID, а отсутствующее описание скрывается.

Без SEMI общий entrypoint Tweaks не загружает интеграцию. Если SEMI установлен, но MineColonies ещё не содержит API M2, Tweaks пропускает регистрацию и предупреждает один раз; автоматического возврата к M1 нет. Заменяйте JAR Tweaks, а не добавляйте второй: M1 и M2 имеют одинаковый modId.

**Сборка, фактические результаты и матрица:** [CROSS_REPO_QA.md](CROSS_REPO_QA.md). Исторический аудит M1 доступен в [неизменённом коммите 71ff5f4](https://github.com/MehanikTMYT/MineColonies_Tweaks/tree/71ff5f4948e54482552b7caa568a0c1d49dd828a/docs/native-emi-tooltips).
