package com.thinity.effect;

import com.thinity.Thinity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * Custom status effect registration. The snake poison registry entry is cached so
 * the HUD/mixin can check it without a registry lookup every frame.
 */
public class ModEffects {
    public static StatusEffect SNAKE_POISON = null;
    public static StatusEffect DROWNING = null;
    // Cached after registration; the client HUD reads this every frame.
    private static RegistryEntry<StatusEffect> SNAKE_POISON_ENTRY = null;
    private static RegistryEntry<StatusEffect> DROWNING_ENTRY = null;

    public static void register() {
        SNAKE_POISON = Registry.register(
                Registries.STATUS_EFFECT,
                Identifier.of(Thinity.MOD_ID, "snake_poison"),
                new SnakePoisonEffect()
        );

        SNAKE_POISON_ENTRY = Registries.STATUS_EFFECT.getEntry(SNAKE_POISON);

        DROWNING = Registry.register(
                Registries.STATUS_EFFECT,
                Identifier.of(Thinity.MOD_ID, "drowning"),
                new DrowningEffect()
        );

        DROWNING_ENTRY = Registries.STATUS_EFFECT.getEntry(DROWNING);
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

    public static RegistryEntry<StatusEffect> getDrowningEntry() {
        if (DROWNING_ENTRY != null) {
            return DROWNING_ENTRY;
        }
        if (DROWNING == null) {
            DROWNING = Registries.STATUS_EFFECT.get(Identifier.of(Thinity.MOD_ID, "drowning"));
        }
        if (DROWNING != null) {
            DROWNING_ENTRY = Registries.STATUS_EFFECT.getEntry(DROWNING);
        }
        return DROWNING_ENTRY;
    }
}
