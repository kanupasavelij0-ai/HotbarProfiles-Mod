package com.example.hotbarprofiles;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import java.util.HashMap;
import java.util.Map;

public class Profile {
    private String name;
    private String activationKey; // Клавиша для активации этого профиля
    private Map<Integer, Integer> slotKeys; // слот -> код клавиши
    
    public Profile(String name) {
        this.name = name;
        this.activationKey = "";
        this.slotKeys = new HashMap<>();
        // Заполняем стандартными клавишами
        int[] defaultKeys = {GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, 
                            GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5, GLFW.GLFW_KEY_6,
                            GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8, GLFW.GLFW_KEY_9};
        for (int i = 0; i < 9; i++) {
            slotKeys.put(i, defaultKeys[i]);
        }
    }
    
    // Применить профиль к игровым настройкам
    public void apply() {
        // Сохраняем текущие настройки перед изменением
        ProfileManager.backupCurrentKeys();
        
        // Применяем новые клавиши
        for (Map.Entry<Integer, Integer> entry : slotKeys.entrySet()) {
            int slot = entry.getKey();
            int keyCode = entry.getValue();
            
            // Получаем KeyBinding для слота
            KeyBinding keyBinding = getKeyBindingForSlot(slot);
            if (keyBinding != null) {
                keyBinding.setBoundKey(InputUtil.fromKeyCode(keyCode, 0));
            }
        }
        
        // Обновляем все KeyBinding
        KeyBinding.updateKeysByCode();
    }
    
    private KeyBinding getKeyBindingForSlot(int slot) {
        return switch (slot) {
            case 0 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar1;
            case 1 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar2;
            case 2 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar3;
            case 3 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar4;
            case 4 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar5;
            case 5 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar6;
            case 6 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar7;
            case 7 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar8;
            case 8 -> net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar9;
            default -> null;
        };
    }
    
    // JSON сериализация
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("activationKey", activationKey);
        
        JsonArray keysArray = new JsonArray();
        for (int i = 0; i < 9; i++) {
            JsonObject keyObj = new JsonObject();
            keyObj.addProperty("slot", i);
            keyObj.addProperty("key", slotKeys.getOrDefault(i, 0));
            keysArray.add(keyObj);
        }
        json.add("keys", keysArray);
        
        return json;
    }
    
    public static Profile fromJson(JsonObject json) {
        Profile profile = new Profile(json.get("name").getAsString());
        if (json.has("activationKey")) {
            profile.setActivationKey(json.get("activationKey").getAsString());
        }
        
        JsonArray keysArray = json.getAsJsonArray("keys");
        for (var element : keysArray) {
            JsonObject keyObj = element.getAsJsonObject();
            int slot = keyObj.get("slot").getAsInt();
            int key = keyObj.get("key").getAsInt();
            profile.setSlotKey(slot, key);
        }
        
        return profile;
    }
    
    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getActivationKey() { return activationKey; }
    public void setActivationKey(String activationKey) { this.activationKey = activationKey; }
    
    public int getSlotKey(int slot) { return slotKeys.getOrDefault(slot, 0); }
    public void setSlotKey(int slot, int keyCode) { slotKeys.put(slot, keyCode); }
    
    public Map<Integer, Integer> getSlotKeys() { return new HashMap<>(slotKeys); }
}