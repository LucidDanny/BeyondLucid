package dev.lucid.lotm.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lucid.lotm.LotmMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class LotmKeybinds {
    public static final String CATEGORY = "key.categories.lotm";

    public static final KeyMapping OPEN_STATUS = new KeyMapping(
            "key.lotm.open_status",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            CATEGORY);

    public static final KeyMapping ABILITY_WHEEL = new KeyMapping(
            "key.lotm.ability_wheel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            CATEGORY);

    private LotmKeybinds() {}

    public static void register(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.registerKeyMapping(OPEN_STATUS);
        event.registerKeyMapping(ABILITY_WHEEL);
    }
}