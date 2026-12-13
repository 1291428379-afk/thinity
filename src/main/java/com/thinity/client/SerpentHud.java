package com.thinity.client;

import com.thinity.item.ModItems;
import com.thinity.item.SerpentChestplateItem;
import com.thinity.item.SerpentSoulData;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Captured-serpent skill bar. Appears above the vanilla hotbar after a baby snake
 * has been absorbed into the chestplate.
 */
public final class SerpentHud implements HudRenderCallback {

    // Bar geometry. Three slots are always drawn; locked slots show an X.
    private static final int SLOT_SIZE = 22;
    private static final int SLOT_GAP = 4;
    private static final int TOTAL_SLOTS = 3;
    private static final String[] KEY_LABELS = {"V", "B", "N"};

    // Slot 1 is element-specific; slots 2/3 are per-serpent area skills.
    private static final Identifier ICON_VENOM_FANG = Identifier.of("thinity", "textures/skill/venom_fang.png");
    private static final Identifier ICON_PHARAOH_CURSE = Identifier.of("thinity", "textures/skill/pharaoh_curse.png");
    private static final Identifier ICON_BLAZE_BREATH = Identifier.of("thinity", "textures/skill/blaze_breath.png");
    private static final Identifier ICON_ABYSS_BITE = Identifier.of("thinity", "textures/skill/abyss_bite.png");
    private static final Identifier ICON_SERPENT_DOMAIN = Identifier.of("thinity", "textures/skill/serpent_domain.png");
    private static final Identifier ICON_FINAL_DOMAIN = Identifier.of("thinity", "textures/skill/final_domain.png");
    private static final Identifier ICON_POISON_MIST = Identifier.of("thinity", "textures/skill/poison_mist.png");
    private static final Identifier ICON_VENOM_STORM = Identifier.of("thinity", "textures/skill/venom_storm.png");
    private static final Identifier ICON_SANDSTORM = Identifier.of("thinity", "textures/skill/sandstorm.png");
    private static final Identifier ICON_PHARAOH_JUDGMENT = Identifier.of("thinity", "textures/skill/pharaoh_judgment.png");
    private static final Identifier ICON_FIRESTORM = Identifier.of("thinity", "textures/skill/firestorm.png");
    private static final Identifier ICON_MAGMA_BURST = Identifier.of("thinity", "textures/skill/magma_burst.png");

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null) return;

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        String element = SerpentSoulData.element(chest);
        // The data component is authoritative; clamp so a corrupted value can
        // never draw outside the three-slot bar.
        int slots = Math.min(TOTAL_SLOTS, Math.max(1, SerpentSoulData.slots(chest)));
        int control = Math.max(0, Math.min(20, SerpentSoulData.control(chest)));
        int accent = elementColor(element);
        String elementName = elementName(element);

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        int barWidth = TOTAL_SLOTS * SLOT_SIZE + (TOTAL_SLOTS - 1) * SLOT_GAP;
        int startX = (screenWidth - barWidth) / 2;
        // Sit above the vanilla hotbar, leaving room for the legend and pips.
        int barY = screenHeight - 94;

        // Element title and the V/B/N skill legend above the bar.
        int titleX = screenWidth / 2 - client.textRenderer.getWidth(elementName) / 2;
        context.drawText(client.textRenderer, elementName, titleX, barY - 22, accent, true);

        String legend = Text.translatable("hud.thinity.skill_legend",
                skillName(element, 0), skillName(element, 1), skillName(element, 2)).getString();
        int legendX = screenWidth / 2 - client.textRenderer.getWidth(legend) / 2;
        context.drawText(client.textRenderer, legend, legendX, barY - 11, 0xFFDDDDDD, true);

        // The chestplate uses a single shared item cooldown for all three
        // skills; getCooldownProgress returns the remaining fraction (0..1).
        float cooldown = player.getItemCooldownManager()
                .getCooldownProgress(ModItems.SNAKE_JADE_CHESTPLATE, tickCounter.getTickDelta(false));

        for (int i = 0; i < TOTAL_SLOTS; i++) {
            int slotX = startX + i * (SLOT_SIZE + SLOT_GAP);
            boolean unlocked = i < slots;
            int border = unlocked ? accent : 0xFF555555;

            context.fill(slotX, barY, slotX + SLOT_SIZE, barY + SLOT_SIZE, 0xCC000000);
            context.fill(slotX + 1, barY + 1, slotX + SLOT_SIZE - 1, barY + SLOT_SIZE - 1,
                    unlocked ? (accent & 0xFFFFFF) | 0x55000000 : 0x55222222);

            // Border.
            context.fill(slotX, barY, slotX + SLOT_SIZE, barY + 1, border);
            context.fill(slotX, barY + SLOT_SIZE - 1, slotX + SLOT_SIZE, barY + SLOT_SIZE, border);
            context.fill(slotX, barY, slotX + 1, barY + SLOT_SIZE, border);
            context.fill(slotX + SLOT_SIZE - 1, barY, slotX + SLOT_SIZE, barY + SLOT_SIZE, border);

            // Skill icon (all textures are 16x16).
            Identifier icon = skillIcon(element, i);
            context.drawTexture(icon, slotX + 3, barY + 3, 0.0F, 0.0F, 16, 16, 16, 16);

            if (!unlocked) {
                // Locked slots stay visible so the player knows what to unlock.
                context.fill(slotX + 1, barY + 1, slotX + SLOT_SIZE - 1, barY + SLOT_SIZE - 1, 0xAA000000);
                context.drawText(client.textRenderer, "X",
                        slotX + SLOT_SIZE - 8, barY + 2, 0xFFFF7777, true);
            } else if (cooldown > 0.0F) {
                // Fill from the top down; the overlay shrinks as the cooldown ends.
                int overlayHeight = (int) ((SLOT_SIZE - 2) * cooldown);
                context.fill(slotX + 1, barY + 1,
                        slotX + SLOT_SIZE - 1, barY + 1 + overlayHeight, 0xAA000000);
            }

            // Key label sits on a small dark patch so it stays readable over the icon.
            context.fill(slotX + 1, barY + 1, slotX + 9, barY + 9, 0x99000000);
            context.drawText(client.textRenderer, KEY_LABELS[i], slotX + 2, barY + 2,
                    unlocked ? 0xFFFFFFFF : 0xFF888888, true);
        }

        // Control pips under the skill slots. Green = safe, yellow = low,
        // red = one cast away from losing the soul.
        int pipWidth = 2;
        int pipGap = 1;
        int pipsWidth = 20 * pipWidth + 19 * pipGap;
        int pipsX = (screenWidth - pipsWidth) / 2;
        int pipsY = barY + SLOT_SIZE + 4;
        int fillColor = control > 10 ? 0xFF55FF55 : control > 4 ? 0xFFFFD24A : 0xFFFF5555;
        for (int i = 0; i < 20; i++) {
            int pipX = pipsX + i * (pipWidth + pipGap);
            context.fill(pipX, pipsY, pipX + pipWidth, pipsY + 4, i < control ? fillColor : 0xFF333333);
        }

        String controlText = Text.translatable("hud.thinity.control", control, 20).getString();
        int controlX = screenWidth / 2 - client.textRenderer.getWidth(controlText) / 2;
        context.drawText(client.textRenderer, controlText, controlX, pipsY + 7, 0xFFCCCCCC, true);
    }

    private static Identifier skillIcon(String element, int slot) {
        // Slot 1 is the element attack, slot 2 is the base area skill and
        // slot 3 is the upgraded area skill.
        if (slot == 0) {
            return switch (element) {
                case "king_cobra" -> ICON_VENOM_FANG;
                case "pharaoh" -> ICON_PHARAOH_CURSE;
                case "blaze" -> ICON_BLAZE_BREATH;
                case "jormungandr" -> ICON_ABYSS_BITE;
                default -> ICON_VENOM_FANG;
            };
        }
        if (slot == 1) {
            return switch (element) {
                case "king_cobra" -> ICON_POISON_MIST;
                case "pharaoh" -> ICON_SANDSTORM;
                case "blaze" -> ICON_FIRESTORM;
                case "jormungandr" -> ICON_SERPENT_DOMAIN;
                default -> ICON_SERPENT_DOMAIN;
            };
        }
        return switch (element) {
            case "king_cobra" -> ICON_VENOM_STORM;
            case "pharaoh" -> ICON_PHARAOH_JUDGMENT;
            case "blaze" -> ICON_MAGMA_BURST;
            case "jormungandr" -> ICON_FINAL_DOMAIN;
            default -> ICON_FINAL_DOMAIN;
        };
    }

    private static String skillName(String element, int slot) {
        // Keep the legend in sync with the icon mapping above.
        if (slot == 0) {
            return switch (element) {
                case "king_cobra" -> Text.translatable("skill.thinity.venom_fang").getString();
                case "pharaoh" -> Text.translatable("skill.thinity.pharaoh_curse").getString();
                case "blaze" -> Text.translatable("skill.thinity.blaze_breath").getString();
                case "jormungandr" -> Text.translatable("skill.thinity.abyss_bite").getString();
                default -> Text.translatable("skill.thinity.elemental_skill").getString();
            };
        }
        if (slot == 1) {
            return switch (element) {
                case "king_cobra" -> Text.translatable("skill.thinity.poison_mist").getString();
                case "pharaoh" -> Text.translatable("skill.thinity.sandstorm").getString();
                case "blaze" -> Text.translatable("skill.thinity.firestorm").getString();
                case "jormungandr" -> Text.translatable("skill.thinity.serpent_domain").getString();
                default -> Text.translatable("skill.thinity.serpent_domain").getString();
            };
        }
        return switch (element) {
            case "king_cobra" -> Text.translatable("skill.thinity.venom_storm").getString();
            case "pharaoh" -> Text.translatable("skill.thinity.pharaoh_judgment").getString();
            case "blaze" -> Text.translatable("skill.thinity.magma_burst").getString();
            case "jormungandr" -> Text.translatable("skill.thinity.final_domain").getString();
            default -> Text.translatable("skill.thinity.final_domain").getString();
        };
    }

    private static int elementColor(String element) {
        return switch (element) {
            case "king_cobra" -> 0xFFFF7AFF;
            case "pharaoh" -> 0xFFFFD76A;
            case "blaze" -> 0xFFFF7A2A;
            case "jormungandr" -> 0xFF5FE08A;
            default -> 0xFF66CCFF;
        };
    }

    private static String elementName(String element) {
        return switch (element) {
            case "king_cobra" -> Text.translatable("element.thinity.king_cobra").getString();
            case "pharaoh" -> Text.translatable("element.thinity.pharaoh").getString();
            case "blaze" -> Text.translatable("element.thinity.blaze").getString();
            case "jormungandr" -> Text.translatable("element.thinity.jormungandr").getString();
            default -> element;
        };
    }
}
