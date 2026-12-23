package io.github.amileblanc.scabbardsport.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ScabbardKeyPayload() implements CustomPacketPayload {
    public static final ScabbardKeyPayload INSTANCE = new ScabbardKeyPayload();

    public static final Type<ScabbardKeyPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("scabbards", "scabbard_key"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ScabbardKeyPayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
