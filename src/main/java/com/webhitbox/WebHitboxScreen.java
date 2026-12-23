package com.webhitbox;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class WebHitboxScreen extends Screen {
    private static final int TOP = 54;
    private static final int ROW = 22;

    private record Choice(String id, String name, ItemStack icon) {}

    private final Screen parent;
    private final List<Choice> all = new ArrayList<>();
    private final List<Choice> shown = new ArrayList<>();
    private final List<Button> rows = new ArrayList<>();
    private String query = "";
    private int offset;

    public WebHitboxScreen(Screen parent) {
        super(Component.translatable("webhitbox.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (all.isEmpty()) {
            for (Item item : BuiltInRegistries.ITEM) {
                if (item instanceof BlockItem blockItem) {
                    String id = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString();
                    if (all.stream().noneMatch(c -> c.id().equals(id))) {
                        all.add(new Choice(id, blockItem.getBlock().getName().getString(), new ItemStack(item)));
                    }
                }
            }
            all.sort(Comparator.comparing(Choice::name));
        }

        EditBox search = new EditBox(font, width / 2 - 100, 26, 200, 20,
                Component.translatable("webhitbox.search"));
        search.setHint(Component.translatable("webhitbox.search"));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            offset = 0;
            refresh();
        });
        addRenderableWidget(search);

        rows.clear();
        int count = Math.max(1, (height - TOP - 36) / ROW);
        for (int i = 0; i < count; i++) {
            int index = i;
            rows.add(addRenderableWidget(Button.builder(Component.empty(), button -> {
                WebHitboxConfig.toggleBlock(shown.get(offset + index).id());
                refresh();
            }).bounds(width / 2 - 100, TOP + i * ROW, 220, 20).build()));
        }

        addRenderableWidget(Button.builder(label(), button -> {
            WebHitboxConfig.toggle();
            button.setMessage(label());
        }).bounds(width / 2 - 155, height - 28, 200, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 + 55, height - 28, 100, 20).build());

        refresh();
    }

    private void refresh() {
        String needle = query.toLowerCase(Locale.ROOT).trim();
        shown.clear();
        for (Choice c : all) {
            if (c.name().toLowerCase(Locale.ROOT).contains(needle) || c.id().contains(needle)) shown.add(c);
        }
        offset = Math.max(0, Math.min(offset, shown.size() - rows.size()));
        for (int i = 0; i < rows.size(); i++) {
            Button row = rows.get(i);
            row.visible = offset + i < shown.size();
            if (row.visible) {
                Choice c = shown.get(offset + i);
                row.setMessage(Component.literal(c.name() + (WebHitboxConfig.isSelected(c.id()) ? ": ON" : ": OFF")));
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        offset -= (int) Math.signum(scrollY) * 3;
        refresh();
        return true;
    }

    private static Component label() {
        return Component.translatable(WebHitboxConfig.isEnabled()
                ? "webhitbox.toggle.on" : "webhitbox.toggle.off");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
        for (int i = 0; i < rows.size() && offset + i < shown.size(); i++) {
            graphics.renderItem(shown.get(offset + i).icon(), width / 2 - 122, TOP + i * ROW + 2);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
