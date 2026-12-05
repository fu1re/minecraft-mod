package com.settings1;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class SecretSettingsScreen extends Screen {
    private static final int PER_PAGE = 7;
    private static int page = 0; // remembered between opens

    private final Screen parent;
    private KeyBinding listening = null;

    public SecretSettingsScreen(Screen parent) {
        super(Text.literal("settings 1"));
        this.parent = parent;
    }

    private KeyBinding[] all() {
        return this.client.options.allKeys;
    }

    private int pageCount() {
        return Math.max(1, (all().length + PER_PAGE - 1) / PER_PAGE);
    }

    @Override
    protected void init() {
        KeyBinding[] all = all();
        page = Math.max(0, Math.min(page, pageCount() - 1));

        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= all.length) break;
            KeyBinding kb = all[idx];
            int y = 40 + i * 24;

            addDrawableChild(ButtonWidget.builder(label(kb), b -> {
                listening = kb;
                clearAndInit();
            }).dimensions(this.width / 2 - 10, y, 150, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> {
                MultiBinds.clear(kb);
                listening = null;
                clearAndInit();
            }).dimensions(this.width / 2 + 145, y, 20, 20).build());
        }

        int by = this.height - 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("< Prev"), b -> {
            page = (page - 1 + pageCount()) % pageCount();
            listening = null;
            clearAndInit();
        }).dimensions(this.width / 2 - 155, by, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 - 50, by, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), b -> {
            page = (page + 1) % pageCount();
            listening = null;
            clearAndInit();
        }).dimensions(this.width / 2 + 55, by, 100, 20).build());
    }

    private Text label(KeyBinding kb) {
        if (listening == kb) return Text.literal("> press a key <");
        List<Integer> extras = MultiBinds.getExtras(kb);
        if (extras.isEmpty()) return Text.literal("+ add key");
        StringBuilder sb = new StringBuilder();
        for (int code : extras) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString());
        }
        return Text.literal(sb.toString());
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listening != null) {
            if (input.key() != GLFW.GLFW_KEY_ESCAPE) {
                MultiBinds.add(listening, input.key());
            }
            listening = null;
            clearAndInit();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // super.render draws the background and the buttons
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Extra keys for each action  (page " + (page + 1) + "/" + pageCount() + ")"),
                this.width / 2, 24, 0xFFA0A0A0);

        KeyBinding[] all = all();
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= all.length) break;
            context.drawTextWithShadow(this.textRenderer,
                    Text.translatable(all[idx].getId()),
                    this.width / 2 - 170, 46 + i * 24, 0xFFFFFFFF);
        }
    }
}
