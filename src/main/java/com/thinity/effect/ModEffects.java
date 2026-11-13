package com.thinity.effect;

import com.thinity.Thinity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import java.util.Optional;

public class ModEffects {
    public static StatusEffect SNAKE_POISON = null;
    private static RegistryEntry<StatusEffect> SNAKE_POISON_ENTRY = null;

    public static void register() {
        SNAKE_POISON = Registry.register(
                Registries.STATUS_EFFECT,
                Identifier.of(Thinity.MOD_ID, "snake_poison"),
                new SnakePoisonEffect()
        );
        // 缓存 RegistryEntry，避免 HUD 每帧查注册表
        SNAKE_POISON_ENTRY = Registries.STATUS_EFFECT.getEntry(SNAKE_POISON);
    }

    public static StatusEffect getSnakePoisonEffect() {
        if (SNAKE_POISON == null) {
            SNAKE_POISON = Registries.STATUS_EFFECT.get(Identifier.of(Thinity.MOD_ID, "snake_poison"));
        }
        return SNAKE_POISON;
    }

    public static RegistryEntry<StatusEffect> getSnakePoisonEntry() {
        if (SNAKE_POISON_ENTRY != null) {
            return SNAKE_POISON_ENTRY;
        }
        StatusEffect effect = getSnakePoisonEffect();
        if (effect != null) {
            SNAKE_POISON_ENTRY = Registries.STATUS_EFFECT.getEntry(effect);
        }
        return SNAKE_POISON_ENTRY;
    }
}