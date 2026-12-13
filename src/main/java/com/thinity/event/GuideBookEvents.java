package com.thinity.event;

import com.thinity.item.ModItems;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.ComponentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gives every player one guide book the first time they join a world.
 *
 * <p>Patchouli is optional. If it is installed, players receive the Patchouli
 * book pointing at {@code thinity:snake_guide}; otherwise they receive the
 * original written guide so the mod still has an in-game introduction.</p>
 *
 * <p>The event is registered on the logical server only. The Patchouli item
 * and its custom component are resolved through registries at runtime, so this
 * class does not create a compile-time dependency on Patchouli.</p>
 */
public final class GuideBookEvents {

    private static final Logger LOGGER = LoggerFactory.getLogger("thinity-guide");
    private static final String GIVEN_TAG = "thinity.guide_given";
    private static final Identifier PATCHOULI_BOOK_ITEM = Identifier.of("patchouli", "guide_book");
    private static final Identifier PATCHOULI_BOOK_COMPONENT = Identifier.of("patchouli", "book");
    private static final Identifier THINITY_BOOK_ID = Identifier.of("thinity", "snake_guide");

    private GuideBookEvents() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;

            // A persistent command tag makes this a first-join gift, not a
            // respawn/relog item duplicator.
            if (player.getCommandTags().contains(GIVEN_TAG)) {
                return;
            }

            // Also cover players who already crafted or were given a guide
            // before this event was installed.
            if (hasGuide(player)) {
                player.addCommandTag(GIVEN_TAG);
                return;
            }

            ItemStack guide = createGuideBook();
            if (guide.isEmpty()) {
                return;
            }

            // insertStack mutates the passed stack, so capture the id first.
            String guideId = Registries.ITEM.getId(guide.getItem()).toString();
            if (!player.getInventory().insertStack(guide)) {
                player.dropItem(guide, false);
            }
            player.addCommandTag(GIVEN_TAG);
            LOGGER.info("Gave {} to {}", guideId, player.getName().getString());
        });
    }

    private static boolean hasGuide(ServerPlayerEntity player) {
        // Check both the built-in guide and the optional Patchouli book.
        Item patchouliBook = Registries.ITEM.get(PATCHOULI_BOOK_ITEM);
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(ModItems.SNAKE_GUIDE)
                    || (patchouliBook != Items.AIR && stack.isOf(patchouliBook))) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack createGuideBook() {
        Item patchouliBook = Registries.ITEM.get(PATCHOULI_BOOK_ITEM);
        ComponentType<?> bookComponent = Registries.DATA_COMPONENT_TYPE.get(PATCHOULI_BOOK_COMPONENT);

        if (patchouliBook != Items.AIR && bookComponent != null) {
            ItemStack stack = new ItemStack(patchouliBook);
            // The component is registered by Patchouli at runtime; no compile
            // dependency on Patchouli is needed here. The codec for
            // patchouli:book is an Identifier, so this cast is safe once the
            // component is present in the registry.
            @SuppressWarnings("unchecked")
            ComponentType<Identifier> typed = (ComponentType<Identifier>) bookComponent;
            stack.set(typed, THINITY_BOOK_ID);
            return stack;
        }

        // Patchouli is not installed (or its component is unavailable): fall
        // back to the written guide that ships with Thinity.
        return new ItemStack(ModItems.SNAKE_GUIDE);
    }
}
