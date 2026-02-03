package com.example.hotbarprofiles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class HotbarProfilesMod implements ClientModInitializer {
    private static KeyBinding openProfilesMenuKey;
    private static KeyBinding resetToDefaultKey;
    
    @Override
    public void onInitializeClient() {
        // Регистрация клавиш
        openProfilesMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.hotbarprofiles.openmenu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            "category.hotbarprofiles.main"
        ));
        
        resetToDefaultKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.hotbarprofiles.reset",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "category.hotbarprofiles.main"
        ));
        
        // Загрузка профилей
        ProfileManager.loadProfiles();
        
        // Регистрация обработчиков
        ActivationKeyHandler.register();
        
        // Обработка тиков клиента
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Открытие меню по O
            while (openProfilesMenuKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new ProfilesMenuScreen());
                }
            }
            
            // Сброс к стандартным настройкам по R
            while (resetToDefaultKey.wasPressed()) {
                if (client.player != null) {
                    ProfileManager.restoreOriginalKeys();
                    client.player.sendMessage(
                        net.minecraft.text.Text.of("Reset hotbar keys to default"),
                        false
                    );
                }
            }
        });
        
        System.out.println("Hotbar Profiles Mod initialized!");
    }
}