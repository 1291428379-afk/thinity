package com.thinity.item;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import com.thinity.entity.BossHatchlingEntity;
import net.minecraft.text.Text;

/** Debug/utility command for testing captured serpent skills. */
public final class SerpentCommand {

    private SerpentCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("thinity")
                        .then(CommandManager.literal("skill")
                                .then(CommandManager.literal("absorb")
                                        .executes(context -> {
                                            ServerCommandSource source = context.getSource();
                                            var player = source.getPlayerOrThrow();
                                            var babies = source.getWorld().getEntitiesByClass(
                                                    BossHatchlingEntity.class,
                                                    player.getBoundingBox().expand(12.0D),
                                                    net.minecraft.entity.Entity::isAlive);
                                            if (babies.isEmpty()) {
                                                source.sendError(Text.literal("No baby snake nearby"));
                                                return 0;
                                            }
                                            boolean ok = SerpentSoulEvents.absorb(player, babies.get(0));
                                            source.sendFeedback(() -> Text.literal(ok ? "Absorbed" : "Failed"), false);
                                            return ok ? 1 : 0;
                                        }))
                                .then(CommandManager.argument("slot", IntegerArgumentType.integer(1, 3))
                                        .executes(context -> {
                                            ServerCommandSource source = context.getSource();
                                            int slot = IntegerArgumentType.getInteger(context, "slot");
                                            SerpentSkillManager.cast(source.getPlayerOrThrow(), slot);
                                            source.sendFeedback(() -> Text.literal("Cast serpent skill " + slot), false);
                                            return 1;
                                        })))));
    }
}
