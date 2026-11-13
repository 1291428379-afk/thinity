package com.thinity.network;

import com.thinity.Thinity;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Packet payload carrying the current set of Blaze Serpent King bone boxes.
 */
public record BlazeHitboxPayload(int entityId, List<BoneBox> boxes) implements CustomPayload {

    public static final int MAX_BOXES = 64;

    public static final CustomPayload.Id<BlazeHitboxPayload> ID =
            new CustomPayload.Id<>(Identifier.of(Thinity.MOD_ID, "blaze_hitbox"));

    public static final PacketCodec<RegistryByteBuf, BlazeHitboxPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeVarInt(value.entityId());
                buf.writeVarInt(value.boxes().size());
                for (BoneBox box : value.boxes()) {
                    buf.writeString(box.bone(), 64);
                    buf.writeDouble(box.minX());
                    buf.writeDouble(box.minY());
                    buf.writeDouble(box.minZ());
                    buf.writeDouble(box.maxX());
                    buf.writeDouble(box.maxY());
                    buf.writeDouble(box.maxZ());
                }
            },
            buf -> {
                int entityId = buf.readVarInt();
                int count = buf.readVarInt();
                if (count < 0 || count > MAX_BOXES) {
                    throw new DecoderException("Too many blaze bone hitboxes: " + count);
                }

                List<BoneBox> boxes = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    boxes.add(new BoneBox(
                            buf.readString(64),
                            buf.readDouble(), buf.readDouble(), buf.readDouble(),
                            buf.readDouble(), buf.readDouble(), buf.readDouble()));
                }
                return new BlazeHitboxPayload(entityId, List.copyOf(boxes));
            }
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
