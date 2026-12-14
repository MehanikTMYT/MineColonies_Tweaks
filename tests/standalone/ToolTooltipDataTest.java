package steve_gall.minecolonies_tweaks.core.client.emi;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public final class ToolTooltipDataTest
{
    private static final String CATEGORY = "minecolonies:tools";
    private static final String NS = "minecolonies";
    private static int cases;

    public static void main(String[] args)
    {
        var custom = new ToolTooltipData.ToolKey("tools_demo", "farm/pick");
        equal(Optional.of(custom), ToolTooltipData.toolKey(CATEGORY, NS, "/tools/tools_demo/farm/pick"));
        equal(Optional.of(new ToolTooltipData.ToolKey("minecolonies_tweaks", "carrot")),
                ToolTooltipData.toolKey(CATEGORY, NS, "/tools/minecolonies_tweaks/carrot"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, null));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "tools/tools_demo/farm/pick"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "/tools/TOOLS_DEMO/pick"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "/tools/tools_demo/"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "/tools/tools_demo"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "/tools//pick"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, NS, "/tools/tools_demo/p ick"));
        equal(Optional.empty(), ToolTooltipData.toolKey("minecolonies:crops", NS, "/tools/tools_demo/pick"));
        equal(Optional.empty(), ToolTooltipData.toolKey(CATEGORY, "other", "/tools/tools_demo/pick"));

        var calls = new AtomicInteger();
        equal(Optional.of("custom"), ToolTooltipData.findCustom(CATEGORY, NS,
                "/tools/tools_demo/farm/pick", key -> {
                    calls.incrementAndGet();
                    return key.equals(custom) ? "custom" : null;
                }));
        equal(1, calls.get());
        // Vanilla ToolUsage entry, not registered by CustomToolType.
        equal(Optional.empty(), ToolTooltipData.findCustom(CATEGORY, NS,
                "/tools/minecolonies/hoe", key -> null));
        equal(Optional.empty(), ToolTooltipData.findCustom("minecolonies:crops", NS,
                "/tools/tools_demo/farm/pick", key -> {
                    throw new AssertionError("Lookup outside the tools category");
                }));

        equal("Tools Demo", ToolTooltipData.sourceName("tools_demo", "Tools Demo"));
        equal("tools_demo", ToolTooltipData.sourceName("tools_demo", null));
        equal("tools_demo", ToolTooltipData.sourceName("tools_demo", " "));
        equal(List.of(), ToolTooltipData.descriptionLines(null, "test.desc"));
        equal(List.of(), ToolTooltipData.descriptionLines("test.desc", "test.desc"));
        equal(List.of(), ToolTooltipData.descriptionLines(" \r\n ", "test.desc"));
        equal(List.of("Description"), ToolTooltipData.descriptionLines("Description", "test.desc"));
        equal(List.of("Первая", "", "Second", "Third"),
                ToolTooltipData.descriptionLines("Первая\r\n\r\nSecond\rThird\n", "test.desc"));

        equal(16, ToolTooltipData.hoverWidth(16, 2, 52));
        equal(50, ToolTooltipData.hoverWidth(200, 2, 52));
        equal(0, ToolTooltipData.hoverWidth(12, 4, 3));
        equal(0, ToolTooltipData.hoverWidth(0, 2, 52));
        System.out.printf("ToolTooltipDataTest: %d checks passed%n", cases);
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
