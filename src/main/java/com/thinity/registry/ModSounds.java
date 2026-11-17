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
    public static final SoundEvent SNAKE_BITE = register("entity.snake.bite");
    public static final SoundEvent POISON_SPRAY = register("entity.snake.poison_spray");
    public static final SoundEvent PHANTOM_CAST = register("entity.snake_phantom.cast");
    public static final SoundEvent PORTAL_OPEN = register("block.snake_portal.open");
    public static final SoundEvent PORTAL_TRAVEL = register("block.snake_portal.travel");
    public static final SoundEvent BOSS_DEATH = register("entity.snake_boss.death");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(Thinity.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
    }

    private ModSounds() {
    }
}
