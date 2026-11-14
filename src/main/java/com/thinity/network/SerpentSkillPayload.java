package com.thinity.network;

import com.thinity.Thinity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client asks the server to cast one of the captured snake's skill slots. */
public record SerpentSkillPayload(int slot) implements CustomPayload {

    public static final CustomPayload.Id<SerpentSkillPayload> ID =
            new CustomPayload.Id<>(Identifier.of(Thinity.MOD_ID, "serpent_skill"));

    public static final PacketCodec<RegistryByteBuf, SerpentSkillPayload> CODEC = PacketCodec.of(
            (value, buf) -> buf.writeVarInt(value.slot()),
            buf -> new SerpentSkillPayload(buf.readVarInt())
    );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
