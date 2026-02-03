package com.example.hotbarprofiles;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ProfilesMenuScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget profileNameField;
    private List<ButtonWidget> profileButtons;
    private Profile selectedProfile;
    private int selectedSlot = -1;
    private boolean waitingForKey = false;
    
    public ProfilesMenuScreen() {
        super(Text.of("Hotbar Profiles"));
        this.parent = net.minecraft.client.MinecraftClient.getInstance().currentScreen;
        this.profileButtons = new ArrayList<>();
    }
    
    @Override
    protected void init() {
        // Поле для имени нового профиля
        profileNameField = new TextFieldWidget(
            textRenderer,
            width / 2 - 100, 40, 200, 20,
            Text.of("New Profile Name")
        );
        addDrawableChild(profileNameField);
        
        // Кнопка создания нового профиля
        addDrawableChild(ButtonWidget.builder(
            Text.of("Create Profile"),
            button -> {
                String name = profileNameField.getText();
                if (!name.isEmpty() && !ProfileManager.getAllProfiles().stream()
                    .anyMatch(p -> p.getName().equals(name))) {
                    
                    Profile newProfile = new Profile(name);
                    ProfileManager.addProfile(newProfile);
                    refreshProfileButtons();
                    profileNameField.setText("");
                }
            }
        ).dimensions(width / 2 - 100, 70, 200, 20).build());
        
        // Кнопки профилей
        refreshProfileButtons();
        
        // Кнопка сохранения и выхода
        addDrawableChild(ButtonWidget.builder(
            Text.of("Save and Close"),
            button -> {
                ProfileManager.saveProfiles();
                close();
            }
        ).dimensions(width / 2 - 100, height - 30, 200, 20).build());
    }
    
    private void refreshProfileButtons() {
        // Удаляем старые кнопки
        for (ButtonWidget button : profileButtons) {
            remove(button);
        }
        profileButtons.clear();
        
        // Создаем новые кнопки
        List<Profile> profiles = ProfileManager.getAllProfiles();
        int buttonY = 100;
        
        for (Profile profile : profiles) {
            ButtonWidget profileButton = ButtonWidget.builder(
                Text.of(profile.getName() + (profile.getActivationKey().isEmpty() ? 
                    "" : " [" + profile.getActivationKey() + "]")),
                button -> {
                    selectedProfile = profile;
                    openProfileEditScreen(profile);
                }
            ).dimensions(width / 2 - 100, buttonY, 150, 20).build();
            
            addDrawableChild(profileButton);
            profileButtons.add(profileButton);
            
            // Кнопка удаления профиля
            ButtonWidget deleteButton = ButtonWidget.builder(
                Text.of("✕"),
                button -> {
                    ProfileManager.removeProfile(profile.getName());
                    refreshProfileButtons();
                    if (selectedProfile == profile) {
                        selectedProfile = null;
                    }
                }
            ).dimensions(width / 2 + 55, buttonY, 20, 20).build();
            
            addDrawableChild(deleteButton);
            profileButtons.add(deleteButton);
            
            buttonY += 25;
        }
    }
    
    private void openProfileEditScreen(Profile profile) {
        client.setScreen(new ProfileEditScreen(profile, this));
    }
    
    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, textRenderer, "Hotbar Profiles", width / 2, 10, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
    
    @Override
    public void close() {
        client.setScreen(parent);
    }
}

// Экран редактирования профиля
class ProfileEditScreen extends Screen {
    private final Profile profile;
    private final Screen parent;
    private TextFieldWidget activationKeyField;
    private ButtonWidget[] slotButtons = new ButtonWidget[9];
    private boolean waitingForKey = false;
    private int selectedSlot = -1;
    
    public ProfileEditScreen(Profile profile, Screen parent) {
        super(Text.of("Edit Profile: " + profile.getName()));
        this.profile = profile;
        this.parent = parent;
    }
    
    @Override
    protected void init() {
        // Поле для клавиши активации
        activationKeyField = new TextFieldWidget(
            textRenderer,
            width / 2 - 100, 40, 150, 20,
            Text.of("Activation Key")
        );
        activationKeyField.setText(profile.getActivationKey());
        activationKeyField.setPlaceholder(Text.of("Press key..."));
        addDrawableChild(activationKeyField);
        
        // Кнопка для установки клавиши активации
        addDrawableChild(ButtonWidget.builder(
            Text.of("Set Activation Key"),
            button -> {
                waitingForKey = true;
                activationKeyField.setText("Press any key...");
            }
        ).dimensions(width / 2 + 60, 40, 140, 20).build());
        
        // Кнопки для слотов хотбара
        int startX = width / 2 - 200;
        int startY = 80;
        int buttonSize = 30;
        
        for (int i = 0; i < 9; i++) {
            final int slot = i;
            String keyName = GLFW.glfwGetKeyName(profile.getSlotKey(i), 0);
            if (keyName == null) keyName = "?";
            
            slotButtons[i] = ButtonWidget.builder(
                Text.of((i + 1) + ": " + keyName),
                button -> {
                    waitingForKey = true;
                    selectedSlot = slot;
                    slotButtons[slot].setMessage(Text.of("Press key..."));
                }
            ).dimensions(startX + (i % 9) * (buttonSize + 5), 
                        startY + (i / 9) * 35, 
                        buttonSize, 20).build();
            
            addDrawableChild(slotButtons[i]);
        }
        
        // Кнопка применения профиля
        addDrawableChild(ButtonWidget.builder(
            Text.of("Apply Profile"),
            button -> {
                profile.apply();
                client.player.sendMessage(Text.of("Applied profile: " + profile.getName()), false);
            }
        ).dimensions(width / 2 - 100, startY + 80, 200, 20).build());
        
        // Кнопка сохранения
        addDrawableChild(ButtonWidget.builder(
            Text.of("Save Changes"),
            button -> {
                profile.setActivationKey(activationKeyField.getText());
                ProfileManager.saveProfiles();
                close();
            }
        ).dimensions(width / 2 - 100, startY + 110, 200, 20).build());
        
        // Кнопка отмены
        addDrawableChild(ButtonWidget.builder(
            Text.of("Cancel"),
            button -> close()
        ).dimensions(width / 2 - 100, startY + 140, 200, 20).build());
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (selectedSlot >= 0 && selectedSlot < 9) {
                // Устанавливаем клавишу для слота
                profile.setSlotKey(selectedSlot, keyCode);
                String keyName = GLFW.glfwGetKeyName(keyCode, 0);
                if (keyName == null) keyName = "Key " + keyCode;
                slotButtons[selectedSlot].setMessage(Text.of((selectedSlot + 1) + ": " + keyName));
                selectedSlot = -1;
            } else {
                // Устанавливаем клавишу активации
                String keyName = GLFW.glfwGetKeyName(keyCode, 0);
                if (keyName == null) keyName = "Key " + keyCode;
                profile.setActivationKey(keyName);
                activationKeyField.setText(keyName);
            }
            waitingForKey = false;
            return true;
        }
        
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, textRenderer, 
            "Edit Profile: " + profile.getName(), width / 2, 10, 0xFFFFFF);
        drawCenteredTextWithShadow(matrices, textRenderer, 
            "Click on slot button and press key to rebind", width / 2, 70, 0xAAAAAA);
        
        super.render(matrices, mouseX, mouseY, delta);
    }
    
    @Override
    public void close() {
        client.setScreen(parent);
    }
}