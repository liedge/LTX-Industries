package liedge.ltxindustries.client;

import com.mojang.blaze3d.platform.InputConstants;
import liedge.limacore.client.util.LimaCoreClientUtil;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.item.ScrollModeSwitchItem;
import liedge.ltxindustries.item.weapon.WeaponItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public final class LTXIKeyMappings
{
    public static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(LTXIndustries.RESOURCES.id("controls"));

    private static final IKeyConflictContext HOLDING_WEAPON_ITEM = inGameHoldingType(WeaponItem.class);
    private static final IKeyConflictContext HOLDING_MODE_SCROLL_ITEM = inGameHoldingType(ScrollModeSwitchItem.class);

    public static final KeyMapping RELOAD_KEY = new KeyMapping(LTXILangKeys.KEYMAP_RELOAD, HOLDING_WEAPON_ITEM, InputConstants.Type.KEYSYM, InputConstants.KEY_R, KEY_CATEGORY);
    public static final KeyMapping MODE_FORWARD_KEY = new KeyMapping(LTXILangKeys.KEYMAP_MODE_FORWARD, HOLDING_MODE_SCROLL_ITEM, InputConstants.Type.KEYSYM, InputConstants.KEY_UP, KEY_CATEGORY);
    public static final KeyMapping MODE_REVERSE_KEY = new KeyMapping(LTXILangKeys.KEYMAP_MODE_REVERSE, HOLDING_MODE_SCROLL_ITEM, InputConstants.Type.KEYSYM, InputConstants.KEY_DOWN, KEY_CATEGORY);

    // helpers
    public static boolean consumeClicks(KeyMapping mapping)
    {
        int n = 0;
        while (mapping.consumeClick())
        {
            n++;
        }
        return n > 0;
    }

    private static IKeyConflictContext inGameHoldingType(Class<? extends ItemLike> itemType)
    {
        return new IKeyConflictContext()
        {
            @Override
            public boolean isActive()
            {
                return KeyConflictContext.IN_GAME.isActive() && itemType.isInstance(LimaCoreClientUtil.getClientMainHandItem().getItem());
            }

            @Override
            public boolean conflicts(IKeyConflictContext other)
            {
                return this == other || other == KeyConflictContext.IN_GAME;
            }
        };
    }
}