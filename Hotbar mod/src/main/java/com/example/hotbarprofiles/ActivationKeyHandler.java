package com.example.hotbarprofiles;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ActivationKeyHandler {
    private static boolean[] keyPressed = new boolean[GLFW.GLFW_KEY_LAST + 1];
    
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            
            for (Profile profile : ProfileManager.getAllProfiles()) {
                String activationKey = profile.getActivationKey();
                if (!activationKey.isEmpty()) {
                    // Пытаемся найти код клавиши по имени
                    int keyCode = getKeyCodeFromName(activationKey);
                    if (keyCode > 0) {
                        long window = client.getWindow().getHandle();
                        boolean isPressed = InputUtil.isKeyPressed(window, keyCode);
                        
                        if (isPressed && !keyPressed[keyCode]) {
                            // Клавиша только что нажата - применяем профиль
                            profile.apply();
                            client.player.sendMessage(
                                net.minecraft.text.Text.of("Activated profile: " + profile.getName()),
                                false
                            );
                            keyPressed[keyCode] = true;
                        } else if (!isPressed) {
                            keyPressed[keyCode] = false;
                        }
                    }
                }
            }
        });
    }
    
    private static int getKeyCodeFromName(String keyName) {
        // Попробуем распознать русские буквы
        if (keyName.length() == 1) {
            char c = keyName.toLowerCase().charAt(0);
            // Простое отображение русских букв (неполное)
            return switch (c) {
                case 'я' -> GLFW.GLFW_KEY_Q;
                case 'ч' -> GLFW.GLFW_KEY_W;
                case 'с' -> GLFW.GLFW_KEY_E;
                case 'м' -> GLFW.GLFW_KEY_R;
                case 'и' -> GLFW.GLFW_KEY_T;
                case 'т' -> GLFW.GLFW_KEY_Y;
                case 'ь' -> GLFW.GLFW_KEY_U;
                case 'б' -> GLFW.GLFW_KEY_I;
                case 'ю' -> GLFW.GLFW_KEY_O;
                default -> 0;
            };
        }
        
        // Пробуем стандартные имена клавиш
        try {
            return (int) GLFW.class.getField("GLFW_KEY_" + keyName.toUpperCase()).get(null);
        } catch (Exception e) {
            return 0;
        }
    }
}