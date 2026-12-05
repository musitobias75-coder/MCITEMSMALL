package com.itemsize;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class ItemSizeMod implements ClientModInitializer {
    // GLFW benennt Tasten nach der US-Belegung. Auf einer deutschen Tastatur
    // liegt Ä auf der Taste, die in GLFW "APOSTROPHE" heißt.
    // Ö = GLFW_KEY_SEMICOLON, Ü = GLFW_KEY_LEFT_BRACKET
    private static final int OPEN_KEY = GLFW.GLFW_KEY_APOSTROPHE;

    private boolean wasDown = false;

    @Override
    public void onInitializeClient() {
        ItemSizeConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long window = mc.getWindow().handle();
            boolean down = GLFW.glfwGetKey(window, OPEN_KEY) == GLFW.GLFW_PRESS;
            if (down && !wasDown && mc.screen == null && mc.player != null) {
                mc.setScreen(new ItemSizeScreen());
            }
            wasDown = down;
        });
    }
}
