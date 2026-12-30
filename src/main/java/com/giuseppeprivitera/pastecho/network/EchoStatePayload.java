package com.giuseppeprivitera.pastecho.network;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.giuseppeprivitera.pastecho.recording.EchoState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the player's current echo state and how many ticks it lasts (0 = no time limit). */
public record EchoStatePayload(EchoState state,int ticks) implements CustomPacketPayload {
    public static final Type<EchoStatePayload> TYPE=new Type<>(PastEcho.id("state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,EchoStatePayload> CODEC=StreamCodec.of(
            (buffer,payload)->{buffer.writeVarInt(payload.state().ordinal());buffer.writeVarInt(payload.ticks());},
            buffer->new EchoStatePayload(EchoState.values()[buffer.readVarInt()],buffer.readVarInt()));
    @Override public Type<EchoStatePayload> type(){return TYPE;}
}
