package steve_gall.minecolonies_tweaks.core.client.emi;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Data rules for the MineColonies tool recipe decorator, without Minecraft or EMI classes. */
final class ToolTooltipData
{
    private static final String PREFIX = "/tools/";
    private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
    private static final Pattern PATH = Pattern.compile("[a-z0-9_./-]+");

    private ToolTooltipData()
    {
    }

    record ToolKey(String namespace, String path) {}

    static Optional<ToolKey> toolKey(final String category, final String recipeNamespace, final String recipePath)
    {
        if (!"minecolonies:tools".equals(category) || !"minecolonies".equals(recipeNamespace)
                || recipePath == null || !recipePath.startsWith(PREFIX))
        {
            return Optional.empty();
        }
        final int split = recipePath.indexOf('/', PREFIX.length());
        if (split < 0)
        {
            return Optional.empty();
        }
        final String namespace = recipePath.substring(PREFIX.length(), split);
        final String path = recipePath.substring(split + 1);
        return NAMESPACE.matcher(namespace).matches() && PATH.matcher(path).matches()
                ? Optional.of(new ToolKey(namespace, path)) : Optional.empty();
    }

    static <T> Optional<T> findCustom(final String category, final String recipeNamespace,
                                      final String recipePath, final Function<ToolKey, T> lookup)
    {
        return toolKey(category, recipeNamespace, recipePath).map(lookup);
    }

    static String sourceName(final String namespace, final String displayName)
    {
        return displayName == null || displayName.isBlank() ? namespace : displayName;
    }

    static List<String> descriptionLines(final String resolved, final String translationKey)
    {
        if (resolved == null || resolved.isBlank() || resolved.equals(translationKey))
        {
            return List.of();
        }
        return resolved.lines().toList();
    }

    static int hoverWidth(final int titleWidth, final int x, final int firstSlotX)
    {
        return Math.max(0, Math.min(titleWidth, firstSlotX - x));
    }
}
