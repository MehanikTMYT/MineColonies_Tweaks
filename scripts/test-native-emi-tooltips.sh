#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
bin=""
if [[ -n "${JAVA_HOME:-}" ]]; then
    bin="${JAVA_HOME}/bin/"
fi
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
"${bin}javac" -encoding UTF-8 --release 25 -Xlint:all -Werror -d "$classes" \
    src/main/java/steve_gall/minecolonies_tweaks/core/client/emi/ToolTooltipData.java \
    tests/standalone/ToolTooltipDataTest.java
"${bin}java" -cp "$classes" steve_gall.minecolonies_tweaks.core.client.emi.ToolTooltipDataTest
python3 - <<'PY'
import json
from pathlib import Path

resources = Path("src/main/resources")
key = "minecolonies_tweaks.emi.tool_type.source"
for locale in ("en_us", "ru_ru"):
    pairs = json.loads((resources / "assets/minecolonies_tweaks/lang" / f"{locale}.json").read_text(),
                       object_pairs_hook=list)
    match = [value for name, value in pairs if name == key]
    if len(match) != 1 or match[0].count("%s") != 1:
        raise SystemExit(f"Incorrect localization for {locale}: {match!r}")
for path in resources.glob("*.mixin.*.json"):
    config = json.loads(path.read_text())
    if any("ToolRecipeCategoryMixin" in name for key in ("mixins", "client", "server") for name in config.get(key, [])):
        raise SystemExit(f"Legacy JEI mixin enabled in {path}")
main = Path("src/main/java/steve_gall/minecolonies_tweaks/core")
plugin = (main / "client/emi/MineColoniesTweaksEmiPlugin.java").read_text()
if plugin.count("registry.addRecipeDecorator(") != 1 or "registry.addRecipe(" in plugin or "registry.addCategory(" in plugin:
    raise SystemExit("Expected one decorator and no recipe or category registration")
if any("MineColoniesTweaksEmiPlugin" in p.read_text() for p in (main / "common").rglob("*.java")):
    raise SystemExit("Common sources must not link the optional EMI entrypoint")
print("Static wiring checks: EN/RU; disabled JEI mixin; one decorator; no common linkage")
PY
