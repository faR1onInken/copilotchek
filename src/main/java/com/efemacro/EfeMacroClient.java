package com.efemacro;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.screen.slot.Slot;
import org.lwjgl.glfw.GLFW;

public class EfeMacroClient implements ClientModInitializer {
    private static KeyBinding trigger;

    @Override
    public void onInitializeClient() {
        trigger = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.efemacro.trigger", InputUtil.Type.KEYSYM, GLFW_KEY_UNKNOWN(), "category.efemacro"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (trigger.wasPressed()) run(client);
        });
    }

    private static int GLFW_KEY_UNKNOWN() { return GLFW.GLFW_KEY_UNKNOWN; }

    private static void run(MinecraftClient c) {
        if (c.player == null || c.currentScreen != null) return;

        // запоминаем зажатые клавиши (бег и т.д.), чтобы открытие экрана их не сбросило
        KeyBinding[] keys = c.options.allKeys;
        boolean[] was = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) was[i] = keys[i].isPressed();

        // E: открыть инвентарь (курсор встаёт в центр окна, как обычно)
        c.setScreen(new InventoryScreen(c.player));

        if (c.currentScreen instanceof HandledScreen<?> hs) {
            // определяем слот под курсором сразу, не дожидаясь отрисовки
            Window w = c.getWindow();
            double mx = c.mouse.getX() * w.getScaledWidth() / (double) w.getWidth();
            double my = c.mouse.getY() * w.getScaledHeight() / (double) w.getHeight();
            Slot slot = hs.getSlotAt(mx, my);
            hs.focusedSlot = slot;

            // F: обмен слота под курсором с левой рукой
            int code = KeyBindingHelper.getBoundKeyOf(c.options.swapHandsKey).getCode();
            hs.keyPressed(code, 0, 0);
        }

        // E: закрыть инвентарь
        c.player.closeHandledScreen();

        // вернуть зажатые клавиши
        for (int i = 0; i < keys.length; i++) keys[i].setPressed(was[i]);
    }
}
