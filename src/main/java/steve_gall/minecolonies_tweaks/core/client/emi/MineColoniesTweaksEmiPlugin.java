package steve_gall.minecolonies_tweaks.core.client.emi;

import java.util.ArrayList;
import java.util.List;

import com.minecolonies.core.compatibility.emi.MineColoniesToolEmiRecipe;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import steve_gall.minecolonies_tweaks.api.common.tool.CustomToolType;

import static com.minecolonies.api.util.constant.Constants.MAX_BUILDING_LEVEL;

/**
 * Annotation-discovered by SEMI on the client; never referenced by Tweaks' own mod entrypoint.
 */
@EmiEntrypoint
public final class MineColoniesTweaksEmiPlugin implements EmiPlugin
{
    // Public MineColonies port 0d7c388: addWidgets places the title at (2,22);
    // the set of six slot columns starts at SLOT_X. No widget lookup is exposed by WidgetHolder.
    private static final int RECIPE_WIDTH = 162;
    private static final int RECIPE_HEIGHT = 50;
    private static final int TITLE_X = 2;
    private static final int TITLE_Y = 22;
    private static final int FIRST_SLOT_X = RECIPE_WIDTH - 2 - (MAX_BUILDING_LEVEL + 1) * 18;
    private static final String SOURCE_KEY = "minecolonies_tweaks.emi.tool_type.source";

    @Override
    public void register(final EmiRegistry registry)
    {
        registry.addRecipeDecorator(MineColoniesTweaksEmiPlugin::decorateTool);
    }

    private static void decorateTool(final EmiRecipe recipe, final WidgetHolder widgets)
    {
        final Identifier recipeId = recipe.getId();
        if (!(recipe instanceof MineColoniesToolEmiRecipe) || recipeId == null
                || recipe.getDisplayWidth() != RECIPE_WIDTH || recipe.getDisplayHeight() != RECIPE_HEIGHT)
        {
            return;
        }

        final CustomToolType custom = ToolTooltipData.findCustom(
                recipe.getCategory().getId().toString(), recipeId.getNamespace(), recipeId.getPath(),
                key -> CustomToolType.find(Identifier.fromNamespaceAndPath(key.namespace(), key.path()))
        ).orElse(null);
        if (custom == null)
        {
            return;
        }

        final Identifier toolId = custom.getName();
        final String namespace = toolId.getNamespace();
        final Minecraft client = Minecraft.getInstance();
        final Font font = client.font;
        final Component name = custom.getDisplayName();
        final String plainName = name.getString();
        final Component heading = plainName.isBlank() || plainName.equals(custom.getDefaultDisplayNameTranslationKey())
                ? Component.literal(toolId.toString()) : name;
        final int width = ToolTooltipData.hoverWidth(font.width(name),
                TITLE_X, Math.min(FIRST_SLOT_X, widgets.getWidth()));
        final int height = Math.min(font.lineHeight, widgets.getHeight() - TITLE_Y);
        if (width <= 0 || height <= 0)
        {
            return;
        }

        final String sourceDisplayName = ModList.get().getModContainerById(namespace)
                .map(mod -> mod.getModInfo().getDisplayName()).orElse(null);
        final Component source = Component.translatable(SOURCE_KEY,
                ToolTooltipData.sourceName(namespace, sourceDisplayName))
                .withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC);

        final var lines = new ArrayList<ClientTooltipComponent>();
        final int wrapWidth = Math.max(1, Math.min(240, client.getWindow().getGuiScaledWidth() - 24));
        addWrapped(lines, font, heading, wrapWidth);
        for (final String line : ToolTooltipData.descriptionLines(
                custom.getTooltip().getString(), custom.getDefaultTooltipTranslationKey()))
        {
            addWrapped(lines, font, Component.literal(line), wrapWidth);
        }
        addWrapped(lines, font, source, wrapWidth);
        widgets.addTooltip(List.copyOf(lines), TITLE_X, TITLE_Y, width, height);
    }

    private static void addWrapped(final List<ClientTooltipComponent> out, final Font font,
                                   final Component line, final int width)
    {
        if (line.getString().isBlank())
        {
            out.add(ClientTooltipComponent.create(Component.empty().getVisualOrderText()));
        }
        else
        {
            font.split(line, width).forEach(part -> out.add(ClientTooltipComponent.create(part)));
        }
    }
}
