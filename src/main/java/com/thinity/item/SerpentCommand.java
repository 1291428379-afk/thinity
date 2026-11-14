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
                                .then(CommandManager.literal("stone")
                                        .then(CommandManager.literal("growth")
                                                .executes(context -> applyStone(context.getSource(), true)))
                                        .then(CommandManager.literal("delay")
                                                .executes(context -> applyStone(context.getSource(), false))))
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

    private static int applyStone(ServerCommandSource source, boolean growth) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = source.getPlayerOrThrow();
        var chest = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
        if (!SerpentSoulData.hasSoul(chest)) {
            source.sendError(Text.literal("No absorbed serpent"));
            return 0;
        }
        int g = SerpentSoulData.growth(chest);
        int c = SerpentSoulData.control(chest);
        int s = SerpentSoulData.slots(chest);
        if (growth) {
            if (g >= 2) {
                source.sendError(Text.literal("Already final form"));
                return 0;
            }
            g++;
            s = Math.min(3, s + 1);
        } else {
            c = Math.min(20, c + 5);
        }
        SerpentSoulData.update(chest, g, c, s);
        source.sendFeedback(() -> Text.literal(growth ? "Growth applied" : "Delay applied"), false);
        return 1;
    }
}
