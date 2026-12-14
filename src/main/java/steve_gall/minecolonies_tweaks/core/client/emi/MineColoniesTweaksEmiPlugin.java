package steve_gall.minecolonies_tweaks.core.client.emi;

import java.util.ArrayList;
import java.util.List;

import com.minecolonies.api.client.emi.ToolEmiTooltips;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import steve_gall.minecolonies_tweaks.api.common.tool.CustomToolType;
import steve_gall.minecolonies_tweaks.core.common.MineColoniesTweaks;

/** Discovered only by SEMI; the common mod entrypoint does not link this class. */
@EmiEntrypoint
public final class MineColoniesTweaksEmiPlugin implements EmiPlugin
{
    private static final String API_CLASS = "com.minecolonies.api.client.emi.ToolEmiTooltips";
    private static final String SOURCE_KEY = "minecolonies_tweaks.emi.tool_type.source";
    private static final Identifier PROVIDER_ID = Identifier.fromNamespaceAndPath("minecolonies_tweaks", "custom_tool_details");
    private static boolean missingApiLogged;

    @Override
    public void register(final EmiRegistry registry)
    {
        if (hasMineColoniesApi())
        {
            ApiLink.registerProvider();
        }
    }

    private static boolean hasMineColoniesApi()
    {
        try
        {
            // A pre-M2 MineColonies remains playable; the optional tooltip just stays absent.
            Class.forName(API_CLASS, false, MineColoniesTweaksEmiPlugin.class.getClassLoader());
            return true;
        }
        catch (final ClassNotFoundException missing)
        {
            if (!missingApiLogged)
            {
                missingApiLogged = true;
                MineColoniesTweaks.LOGGER.warn("Custom tool tooltips require MineColonies with the tool EMI tooltip API");
            }
            return false;
        }
    }

    private static List<Component> linesFor(final Identifier toolId)
    {
        return ToolTooltipData.ifCustom(CustomToolType.find(toolId), custom ->
        {
            final Component name = custom.getDisplayName();
            final Component heading = ToolTooltipData.useFallbackName(name.getString(), custom.getDefaultDisplayNameTranslationKey())
              ? Component.literal(toolId.toString()) : name;
            final String namespace = toolId.getNamespace();
            final String owner = ModList.get().getModContainerById(namespace)
              .map(mod -> mod.getModInfo().getDisplayName()).orElse(null);
            final Component source = Component.translatable(SOURCE_KEY, ToolTooltipData.sourceName(namespace, owner))
              .withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC);

            final List<Component> lines = new ArrayList<>();
            lines.add(heading);
            ToolTooltipData.descriptionLines(custom.getTooltip().getString(), custom.getDefaultTooltipTranslationKey())
              .forEach(line -> lines.add(Component.literal(line)));
            lines.add(source);
            return List.copyOf(lines);
        });
    }

    // Keep the new API's bytecode reference out of the optionally loaded EMI entrypoint.
    private static final class ApiLink
    {
        private static void registerProvider()
        {
            ToolEmiTooltips.register(PROVIDER_ID, MineColoniesTweaksEmiPlugin::linesFor);
        }
    }
}
