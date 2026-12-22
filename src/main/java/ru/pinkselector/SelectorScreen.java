package ru.pinkselector;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class SelectorScreen extends Screen {
    private enum Category { SWORD, APPLE, ENCHANTED, TOTEM }
    private Category category = Category.SWORD;
    private String status = "Выбери категорию и текстуру";

    public SelectorScreen() { super(Text.literal("Pink Selector")); }

    @Override
    protected void init() { rebuild(); }

    private void rebuild() {
        clearChildren();
        int left = width / 2 - 190;
        int top = height / 2 - 105;
        addDrawableChild(ButtonWidget.builder(Text.literal("Меч"), b -> { category = Category.SWORD; rebuild(); }).dimensions(left, top, 88, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Яблоко"), b -> { category = Category.APPLE; rebuild(); }).dimensions(left + 92, top, 88, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Чарка"), b -> { category = Category.ENCHANTED; rebuild(); }).dimensions(left + 184, top, 88, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Тотем"), b -> { category = Category.TOTEM; rebuild(); }).dimensions(left + 276, top, 88, 20).build());

        int y = top + 36;
        switch (category) {
            case SWORD -> {
                addOption(left, y, "Алмазный меч", "diamond_sword.png", "sword");
                addOption(left, y + 27, "Незеритовый меч", "netherite_sword.png", "sword");
                addOption(left, y + 54, "Коса", "abominable_scythe.png", "sword");
                addOption(left, y + 81, "Булава", "mace.png", "sword");
            }
            case APPLE -> addOption(left, y, "Золотое яблоко", "golden_apple.png", "apple");
            case ENCHANTED -> addOption(left, y, "Зачарованное золотое яблоко", "enchanted_golden_apple.png", "enchanted");
            case TOTEM -> addOption(left, y, "Тотем бессмертия", "totem_of_undying.png", "totem");
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close()).dimensions(width / 2 - 45, top + 145, 90, 20).build());
    }

    private void addOption(int x, int y, String label, String file, String type) {
        addDrawableChild(ButtonWidget.builder(Text.literal("Применить: " + label), b -> apply(file, type)).dimensions(x, y, 250, 22).build());
    }

    private void apply(String file, String type) {
        try {
            MinecraftClientAccess.installPack(file, type);
            status = "Применено: " + file;
            MinecraftClientAccess.reload();
        } catch (Exception e) {
            status = "Ошибка: " + e.getMessage();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int x = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, "Pink Selector", x, height / 2 - 130, 0xFFFF80C0);
        context.drawCenteredTextWithShadow(textRenderer, status, x, height / 2 + 83, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }

    private static class MinecraftClientAccess {
        private static final String PACK = "PinkSelector";
        static void installPack(String file, String type) throws IOException {
            var client = PinkSelectorClient.client();
            Path root = client.runDirectory.toPath().resolve("resourcepacks").resolve(PACK);
            Path target = root.resolve("assets/minecraft/textures/item");
            Files.createDirectories(target);
            Path source = Path.of("assets/pinkselector/textures").resolve(file);
            try (var in = SelectorScreen.class.getClassLoader().getResourceAsStream("assets/pinkselector/textures/" + file)) {
                if (in == null) throw new IOException("Текстура не найдена: " + file);
                Files.copy(in, target.resolve(file), StandardCopyOption.REPLACE_EXISTING);
            }
            String targetName = switch (type) {
                case "sword" -> "diamond_sword.png";
                case "apple" -> "golden_apple.png";
                case "enchanted" -> "enchanted_golden_apple.png";
                case "totem" -> "totem_of_undying.png";
                default -> throw new IOException("Неизвестный тип предмета");
            };
            Files.copy(target.resolve(file), target.resolve(targetName), StandardCopyOption.REPLACE_EXISTING);
            if (type.equals("sword")) Files.copy(target.resolve(file), target.resolve("netherite_sword.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(root.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":75,\"description\":\"Pink Selector - selected item textures\"}}\n");
            client.options.resourcePacks.add("file/" + PACK);
        }
        static void reload() { PinkSelectorClient.client().reloadResources(); }
    }
}
