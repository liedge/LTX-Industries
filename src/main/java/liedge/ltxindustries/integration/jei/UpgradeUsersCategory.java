package liedge.ltxindustries.integration.jei;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import liedge.limacore.util.LimaRegistryUtil;
import liedge.ltxindustries.client.ClientUpgradeUsers;
import liedge.ltxindustries.client.LTXILangKeys;
import liedge.ltxindustries.item.UpgradeModuleItem;
import liedge.ltxindustries.lib.upgrades.Upgrade;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawablesView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

final class UpgradeUsersCategory extends LTXIBaseCategory<UpgradeUsersCategory.Entry>
{
    static List<Entry> getAllRecipes()
    {
        List<Entry> recipes = new ObjectArrayList<>();

        ClientUpgradeUsers.INSTANCE.forEachItem((key, list) ->
        {
            Item item = BuiltInRegistries.ITEM.getValue(key);
            ItemStack icon = item != null ? item.getDefaultInstance() : ItemStack.EMPTY;

            if (!icon.isEmpty()) recipes.add(new Entry(icon, list));
        });

        ClientUpgradeUsers.INSTANCE.forEachBlockEntity((key, list) ->
        {
            BlockEntityType<?> beType = BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(key);
            if (beType != null)
            {
                beType.getValidBlocks()
                        .stream()
                        .map(b -> b.asItem().getDefaultInstance())
                        .filter(s -> !s.isEmpty())
                        .forEach(icon -> recipes.add(new Entry(icon, list)));
            }
        });

        return recipes;
    }

    UpgradeUsersCategory(IGuiHelper helper, IRecipeType<Entry> recipeType)
    {
        super(helper, recipeType, LTXILangKeys.GUI_UPGRADES.translate(), null, 142, 110);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Entry recipe, IFocusGroup focuses)
    {
        builder.addInputSlot().add(recipe.item).setStandardSlotBackground();

        for (Holder<Upgrade> upgrade : recipe.upgrades)
        {
            builder.addOutputSlot().add(UpgradeModuleItem.get(upgrade, upgrade.value().maxRank()));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Entry recipe, IFocusGroup focuses)
    {
        Component name = recipe.item.getItemName();
        builder.addText(name, getWidth() - 22, 20)
                .setPosition(22, 0)
                .setColor(0xff505050)
                .setLineSpacing(0)
                .setTextAlignment(VerticalAlignment.CENTER)
                .setTextAlignment(HorizontalAlignment.CENTER);

        IRecipeSlotDrawablesView slots = builder.getRecipeSlots();
        List<IRecipeSlotDrawable> outputSlots = slots.getSlots(RecipeIngredientRole.OUTPUT);

        IScrollGridWidget scrollGrid = builder.addScrollGridWidget(outputSlots, 7, 5);
        scrollGrid.setPosition(0, 0, getWidth(), getHeight(), HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM);

        IRecipeSlotDrawable inputSlot = slots.getSlots(RecipeIngredientRole.INPUT).getFirst();
        inputSlot.setPosition(scrollGrid.getScreenRectangle().position().x() + 1, 1);
    }

    @Override
    public Identifier getIdentifier(Entry recipe)
    {
        return LimaRegistryUtil.getItemId(recipe.item.getItem());
    }

    record Entry(ItemStack item, List<Holder<Upgrade>> upgrades)
    { }
}