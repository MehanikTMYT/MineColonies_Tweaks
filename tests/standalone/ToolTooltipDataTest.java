package steve_gall.minecolonies_tweaks.core.client.emi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

public final class ToolTooltipDataTest
{
    private static int cases;

    public static void main(String[] args) throws Exception
    {
        equal(List.of(), ToolTooltipData.ifCustom(null, ignored ->
        {
            throw new AssertionError("Standard tools do not resolve supplemental lines");
        }));
        equal(List.of("heading", "body", "owner"), ToolTooltipData.ifCustom("body",
          text -> List.of("heading", text, "owner")));

        equal(true, ToolTooltipData.useFallbackName(null, "test.name"));
        equal(true, ToolTooltipData.useFallbackName("", "test.name"));
        equal(true, ToolTooltipData.useFallbackName("test.name", "test.name"));
        equal(false, ToolTooltipData.useFallbackName("Капуста", "test.name"));
        equal("Tools Demo", ToolTooltipData.sourceName("tools_demo", "Tools Demo"));
        equal("tools_demo", ToolTooltipData.sourceName("tools_demo", null));
        equal("tools_demo", ToolTooltipData.sourceName("tools_demo", " "));
        equal(List.of(), ToolTooltipData.descriptionLines(null, "test.desc"));
        equal(List.of(), ToolTooltipData.descriptionLines("test.desc", "test.desc"));
        equal(List.of(), ToolTooltipData.descriptionLines(" \r\n ", "test.desc"));
        equal(List.of("Description"), ToolTooltipData.descriptionLines("Description", "test.desc"));
        equal(List.of("Первая", "", "Second", "Third"),
          ToolTooltipData.descriptionLines("Первая\r\n\r\nSecond\rThird\n", "test.desc"));
        var longLine = "Описание ".repeat(120);
        equal(List.of(longLine, "Next"), ToolTooltipData.descriptionLines(longLine + "\nNext", "test.desc"));

        var activeDescription = new String[] {"Carrots\nGrow"};
        java.util.function.Function<String, List<String>> provider = key ->
          ToolTooltipData.descriptionLines(activeDescription[0], key);
        equal(List.of("Carrots", "Grow"), ToolTooltipData.ifCustom("test.desc", provider));
        activeDescription[0] = "Морковь\nРастёт";
        equal(List.of("Морковь", "Растёт"), ToolTooltipData.ifCustom("test.desc", provider));
        equal("Mod: %s", sourceLabel("en_us"));
        equal("Мод: %s", sourceLabel("ru_ru"));
        System.out.printf("ToolTooltipDataTest: %d checks passed%n", cases);
    }

    private static String sourceLabel(String locale) throws Exception
    {
        var path = Path.of("src/main/resources/assets/minecolonies_tweaks/lang", locale + ".json");
        var key = Pattern.quote("minecolonies_tweaks.emi.tool_type.source");
        var pairs = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(Files.readString(path));
        if (!pairs.find())
        {
            throw new AssertionError("Missing source label in " + locale);
        }
        var result = pairs.group(1);
        if (pairs.find())
        {
            throw new AssertionError("Duplicate source label in " + locale);
        }
        return result;
    }

    private static void equal(Object expected, Object actual)
    {
        if (!expected.equals(actual))
        {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
        cases++;
    }
}
