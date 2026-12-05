package com.itemsize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public final class ItemSizeConfig {
    public static final float MIN = 0.1f;
    public static final float MAX = 3.0f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("itemsize.json");

    private static final Map<String, Float> SCALES = new HashMap<>();
    private static final Map<Item, Float> CACHE = new IdentityHashMap<>();

    private ItemSizeConfig() {}

    private static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static float get(Item item) {
        if (SCALES.isEmpty()) return 1.0f;
        return CACHE.computeIfAbsent(item, i -> SCALES.getOrDefault(idOf(i), 1.0f));
    }

    public static float get(ItemStack stack) {
        return stack.isEmpty() ? 1.0f : get(stack.getItem());
    }

    public static void set(Item item, float scale) {
        scale = Math.max(MIN, Math.min(MAX, scale));
        String id = idOf(item);
        if (Math.abs(scale - 1.0f) < 0.001f) SCALES.remove(id);
        else SCALES.put(id, scale);
        CACHE.clear();
    }

    public static void load() {
        SCALES.clear();
        CACHE.clear();
        if (!Files.exists(FILE)) return;
        try {
            JsonObject obj = GSON.fromJson(Files.readString(FILE), JsonObject.class);
            if (obj == null) return;
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                try {
                    float v = e.getValue().getAsFloat();
                    SCALES.put(e.getKey(), Math.max(MIN, Math.min(MAX, v)));
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            System.err.println("[itemsize] Konnte Config nicht laden: " + ex);
        }
    }

    public static void save() {
        try {
            JsonObject obj = new JsonObject();
            SCALES.forEach(obj::addProperty);
            Files.writeString(FILE, GSON.toJson(obj));
        } catch (IOException ex) {
            System.err.println("[itemsize] Konnte Config nicht speichern: " + ex);
        }
    }
}
