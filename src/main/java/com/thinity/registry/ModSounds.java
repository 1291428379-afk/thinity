package com.thinity.registry;

import com.thinity.Thinity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/** Registered custom sound events. The OGG files live in assets/thinity/sounds. */
public final class ModSounds {

    public static final SoundEvent SNAKE_HISS = register("entity.snake.hiss");
    public static final SoundEvent KING_COBRA_ROAR = register("entity.king_cobra.roar");
    public static final SoundEvent BLAZE_SERPENT_ROAR = register("entity.blaze_serpent_king.roar");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(Thinity.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
    }

    private ModSounds() {
    }
}
