package dev.lucid.lotm.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class LotmKeybinds {
    public static final String CATEGORY = "key.categories.lotm";

    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.lotm.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping OPEN_STATUS = new KeyMapping(
            "key.lotm.open_status", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);
    public static final KeyMapping WHEEL = new KeyMapping(
            "key.lotm.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping OPEN_CODEX = new KeyMapping(
            "key.lotm.open_codex", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY);

    public static final KeyMapping SLOT_1 = new KeyMapping(
            "key.lotm.slot_1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
    public static final KeyMapping SLOT_2 = new KeyMapping(
            "key.lotm.slot_2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyMapping SLOT_3 = new KeyMapping(
            "key.lotm.slot_3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);

    private LotmKeybinds() {}

    public static void register(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
        event.register(OPEN_STATUS);
        event.register(WHEEL);
        event.register(OPEN_CODEX);
        event.register(SLOT_1);
        event.register(SLOT_2);
        event.register(SLOT_3);
    }
}