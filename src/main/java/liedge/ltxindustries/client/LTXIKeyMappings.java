package liedge.ltxindustries.client;

import com.mojang.blaze3d.platform.InputConstants;
import liedge.limacore.client.util.LimaCoreClientUtil;
import liedge.ltxindustries.LTXIndustries;
import liedge.ltxindustries.item.weapon.WeaponItem;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class LTXIKeyMappings
{
    @SuppressWarnings("deprecation")
    public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(LTXIndustries.RESOURCES.id("controls"));

    public static final String RELOAD_KEY_SUBTITLE = LTXIndustries.RESOURCES.translationKey("key.{}.reload_weapon");
    public static final String AIM_KEY_SUBTITLE = LTXIndustries.RESOURCES.translationKey("key.{}.aim_weapon");

    private static final IKeyConflictContext WEAPON_CONFLICT_CONTEXT = new IKeyConflictContext()
    {
        @Override
        public boolean isActive()
        {
            return KeyConflictContext.IN_GAME.isActive() && LimaCoreClientUtil.getClientMainHandItem().getItem() instanceof WeaponItem;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other)
        {
            return this == other;
        }
    };

    public static final KeyMapping RELOAD_KEY = new KeyMapping(RELOAD_KEY_SUBTITLE, WEAPON_CONFLICT_CONTEXT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY);
    public static final KeyMapping AIM_KEY = new KeyMapping(AIM_KEY_SUBTITLE, WEAPON_CONFLICT_CONTEXT, InputConstants.UNKNOWN, KEY_CATEGORY);
}