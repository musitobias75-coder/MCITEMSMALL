package com.itemsize;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemSizeScreen extends Screen {
    private static final int ROWS = 5;
    private static final int W = 200;
    private static final float STEP = 0.05f;

    private EditBox search;
    private StringWidget selectedLabel;
    private ScaleSlider slider;
    private final List<Button> rowButtons = new ArrayList<>();
    private final List<Item> results = new ArrayList<>();
    private Item selected;
    private String lastSearch = "";

    public ItemSizeScreen() {
        super(Component.literal("Item-Größe"));
    }

    @Override
    protected void init() {
        rowButtons.clear();
        int left = this.width / 2 - W / 2;
        int y = Math.max(6, this.height / 2 - 105);

        addRenderableWidget(new StringWidget(left, y, W, 9, Component.literal("Item-Größe einstellen"), this.font).alignCenter());
        y += 14;

        search = new EditBox(this.font, left, y, W, 20, Component.literal("Suche"));
        search.setHint(Component.literal("Item suchen..."));
        search.setMaxLength(50);
        search.setValue(lastSearch);
        search.setResponder(s -> {
            lastSearch = s;
            updateResults();
        });
        addRenderableWidget(search);
        setInitialFocus(search);
        y += 26;

        for (int i = 0; i < ROWS; i++) {
            final int index = i;
            Button b = Button.builder(Component.empty(), btn -> {
                if (index < results.size()) select(results.get(index));
            }).bounds(left, y, W, 20).build();
            rowButtons.add(b);
            addRenderableWidget(b);
            y += 21;
        }
        y += 6;

        selectedLabel = new StringWidget(left, y, W, 9, Component.literal("Kein Item ausgewählt"), this.font).alignCenter();
        addRenderableWidget(selectedLabel);
        y += 13;

        slider = new ScaleSlider(left, y, W, 20);
        addRenderableWidget(slider);
        y += 24;

        int bw = 47;
        addRenderableWidget(Button.builder(Component.literal("-"), b -> step(-STEP)).bounds(left, y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> step(STEP)).bounds(left + bw + 4, y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> reset()).bounds(left + 2 * (bw + 4), y, bw, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose()).bounds(left + 3 * (bw + 4), y, bw, 20).build());

        if (selected == null && this.minecraft != null && this.minecraft.player != null) {
            ItemStack held = this.minecraft.player.getMainHandItem();
            if (!held.isEmpty()) selected = held.getItem();
        }
        updateResults();
        refreshSelection();
    }

    private void updateResults() {
        results.clear();
        String q = lastSearch.trim().toLowerCase(Locale.ROOT);

        if (q.isEmpty() && selected != null) results.add(selected);

        for (Item item : BuiltInRegistries.ITEM) {
            if (results.size() >= ROWS) break;
            if (item == Items.AIR || results.contains(item)) continue;
            if (q.isEmpty()) {
                results.add(item);
                continue;
            }
            String id = BuiltInRegistries.ITEM.getKey(item).toString().toLowerCase(Locale.ROOT);
            String name = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            if (name.contains(q) || id.contains(q)) results.add(item);
        }

        for (int i = 0; i < rowButtons.size(); i++) {
            Button b = rowButtons.get(i);
            if (i < results.size()) {
                Item item = results.get(i);
                float s = ItemSizeConfig.get(item);
                String name = new ItemStack(item).getHoverName().getString();
                String suffix = Math.abs(s - 1.0f) < 0.001f ? "" : "  (" + format(s) + "x)";
                b.setMessage(Component.literal(name + suffix));
                b.visible = true;
            } else {
                b.visible = false;
            }
        }
    }

    private void select(Item item) {
        selected = item;
        refreshSelection();
    }

    private void refreshSelection() {
        if (selected == null) {
            selectedLabel.setMessage(Component.literal("Kein Item ausgewählt"));
            slider.active = false;
            slider.setScale(1.0f);
        } else {
            selectedLabel.setMessage(Component.literal("Ausgewählt: " + new ItemStack(selected).getHoverName().getString()));
            slider.active = true;
            slider.setScale(ItemSizeConfig.get(selected));
        }
    }

    private void step(float delta) {
        if (selected == null) return;
        float s = Math.round((ItemSizeConfig.get(selected) + delta) * 20f) / 20f;
        s = Math.max(ItemSizeConfig.MIN, Math.min(ItemSizeConfig.MAX, s));
        ItemSizeConfig.set(selected, s);
        slider.setScale(s);
        updateResults();
    }

    private void reset() {
        if (selected == null) return;
        ItemSizeConfig.set(selected, 1.0f);
        slider.setScale(1.0f);
        updateResults();
    }

    @Override
    public void removed() {
        ItemSizeConfig.save();
    }

    private static String format(float s) {
        return String.format(Locale.ROOT, "%.2f", s);
    }

    private class ScaleSlider extends AbstractSliderButton {
        ScaleSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), toSlider(1.0f));
            updateMessage();
        }

        private static double toSlider(float s) {
            return (s - ItemSizeConfig.MIN) / (ItemSizeConfig.MAX - ItemSizeConfig.MIN);
        }

        private float scale() {
            float s = ItemSizeConfig.MIN + (float) this.value * (ItemSizeConfig.MAX - ItemSizeConfig.MIN);
            s = Math.round(s * 20f) / 20f;
            return Math.max(ItemSizeConfig.MIN, Math.min(ItemSizeConfig.MAX, s));
        }

        void setScale(float s) {
            this.value = toSlider(s);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Größe: " + format(scale()) + "x"));
        }

        @Override
        protected void applyValue() {
            if (selected != null) {
                ItemSizeConfig.set(selected, scale());
                updateResults();
            }
        }
    }
}
