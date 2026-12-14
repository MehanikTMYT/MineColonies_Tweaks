package steve_gall.minecolonies_tweaks.core.client.emi;

import java.util.List;
import java.util.function.Function;

/** Presentation decisions that do not need Minecraft or EMI. */
final class ToolTooltipData
{
    private ToolTooltipData()
    {
    }

    static <T, L> List<L> ifCustom(final T custom, final Function<T, List<L>> lines)
    {
        return custom == null ? List.of() : lines.apply(custom);
    }

    static boolean useFallbackName(final String resolved, final String translationKey)
    {
        return resolved == null || resolved.isBlank() || resolved.equals(translationKey);
    }

    static String sourceName(final String namespace, final String displayName)
    {
        return displayName == null || displayName.isBlank() ? namespace : displayName;
    }

    static List<String> descriptionLines(final String resolved, final String translationKey)
    {
        if (useFallbackName(resolved, translationKey))
        {
            return List.of();
        }
        return resolved.lines().toList();
    }
}
