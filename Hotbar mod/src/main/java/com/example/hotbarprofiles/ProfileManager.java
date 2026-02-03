package com.example.hotbarprofiles;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import java.io.*;
import java.nio.file.Path;
import java.util.*;

public class ProfileManager {
    private static final Map<String, Profile> profiles = new HashMap<>();
    private static final Map<Integer, InputUtil.Key> originalKeys = new HashMap<>();
    private static Profile currentProfile = null;
    
    // Загрузка профилей из файла
    public static void loadProfiles() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        File configFile = configDir.resolve("hotbarprofiles.json").toFile();
        
        if (!configFile.exists()) {
            // Создаем дефолтный профиль
            Profile defaultProfile = new Profile("Default");
            profiles.put(defaultProfile.getName(), defaultProfile);
            saveProfiles();
            return;
        }
        
        try (FileReader reader = new FileReader(configFile)) {
            Gson gson = new Gson();
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            
            profiles.clear();
            JsonArray profilesArray = json.getAsJsonArray("profiles");
            for (JsonElement element : profilesArray) {
                Profile profile = Profile.fromJson(element.getAsJsonObject());
                profiles.put(profile.getName(), profile);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Сохранение профилей в файл
    public static void saveProfiles() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        File configFile = configDir.resolve("hotbarprofiles.json").toFile();
        
        JsonObject json = new JsonObject();
        JsonArray profilesArray = new JsonArray();
        
        for (Profile profile : profiles.values()) {
            profilesArray.add(profile.toJson());
        }
        json.add("profiles", profilesArray);
        
        try (FileWriter writer = new FileWriter(configFile)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Создание резервной копии текущих клавиш
    public static void backupCurrentKeys() {
        originalKeys.clear();
        KeyBinding[] hotbarKeys = {
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar1,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar2,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar3,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar4,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar5,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar6,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar7,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar8,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar9
        };
        
        for (int i = 0; i < hotbarKeys.length; i++) {
            originalKeys.put(i, hotbarKeys[i].getBoundKey());
        }
    }
    
    // Восстановление оригинальных клавиш
    public static void restoreOriginalKeys() {
        if (originalKeys.isEmpty()) return;
        
        KeyBinding[] hotbarKeys = {
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar1,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar2,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar3,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar4,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar5,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar6,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar7,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar8,
            net.minecraft.client.MinecraftClient.getInstance().options.keyHotbar9
        };
        
        for (int i = 0; i < hotbarKeys.length; i++) {
            if (originalKeys.containsKey(i)) {
                hotbarKeys[i].setBoundKey(originalKeys.get(i));
            }
        }
        KeyBinding.updateKeysByCode();
    }
    
    // Добавление/удаление профилей
    public static void addProfile(Profile profile) {
        profiles.put(profile.getName(), profile);
        saveProfiles();
    }
    
    public static void removeProfile(String name) {
        profiles.remove(name);
        saveProfiles();
    }
    
    public static Profile getProfile(String name) {
        return profiles.get(name);
    }
    
    public static List<Profile> getAllProfiles() {
        return new ArrayList<>(profiles.values());
    }
    
    public static Profile getProfileByActivationKey(String key) {
        for (Profile profile : profiles.values()) {
            if (profile.getActivationKey().equalsIgnoreCase(key)) {
                return profile;
            }
        }
        return null;
    }
}