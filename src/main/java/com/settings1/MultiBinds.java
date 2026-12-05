package com.settings1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.settings1.mixin.KeyBindingAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class MultiBinds {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("settings_1.json");

    // binding id -> extra keyboard key codes (GLFW)
    private static final Map<String, List<Integer>> EXTRA = new HashMap<>();
    private static final Map<String, Boolean> WAS_DOWN = new HashMap<>();

    public static List<Integer> getExtras(KeyBinding kb) {
        return EXTRA.getOrDefault(kb.getId(), Collections.emptyList());
    }

    public static void add(KeyBinding kb, int code) {
        List<Integer> list = EXTRA.computeIfAbsent(kb.getId(), k -> new ArrayList<>());
        if (!list.contains(code)) list.add(code);
        save();
    }

    public static void clear(KeyBinding kb) {
        EXTRA.remove(kb.getId());
        save();
    }

    // Keyboard keys only (GLFW keyboard codes start at 32).
    private static boolean isDown(long handle, int code) {
        if (code < 32) return false;
        return GLFW.glfwGetKey(handle, code) == GLFW.GLFW_PRESS;
    }

    public static void tick(MinecraftClient mc) {
        long handle = mc.getWindow().getHandle();
        boolean screenOpen = mc.currentScreen != null;

        for (KeyBinding kb : mc.options.allKeys) {
            String id = kb.getId();
            List<Integer> extras = EXTRA.get(id);
            if (extras == null || extras.isEmpty()) continue;

            KeyBindingAccessor acc = (KeyBindingAccessor) kb;
            boolean down = false;
            if (!screenOpen) {
                for (int code : extras) {
                    if (isDown(handle, code)) { down = true; break; }
                }
            }
            boolean was = WAS_DOWN.getOrDefault(id, false);

            if (down && !was) acc.settings1$setTimesPressed(acc.settings1$getTimesPressed() + 1);
            if (down) {
                kb.setPressed(true);
            } else if (was) {
                kb.setPressed(!screenOpen && isDown(handle, acc.settings1$getBoundKey().getCode()));
            }
            WAS_DOWN.put(id, down);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Map<String, List<Integer>> raw = GSON.fromJson(r, new TypeToken<Map<String, List<Integer>>>() {}.getType());
            if (raw == null) return;
            EXTRA.clear();
            raw.forEach((id, codes) -> {
                if (codes != null && !codes.isEmpty()) EXTRA.put(id, new ArrayList<>(codes));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(EXTRA, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
