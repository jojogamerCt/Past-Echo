package com.giuseppeprivitera.pastecho.client;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.giuseppeprivitera.pastecho.network.EchoStatePayload;
import com.giuseppeprivitera.pastecho.recording.EchoState;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class PastEchoClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(PastEcho.id("controls"));
    private static KeyMapping record,replay,clear;
    /** How long the "ready" status stays on screen. */
    private static final int READY_TICKS=200;
    static EchoState state=EchoState.IDLE;static int ticksLeft,totalTicks;
    @Override public void onInitializeClient(){
        record=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.record",InputConstants.KEY_R,CATEGORY));
        replay=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.replay",InputConstants.KEY_V,CATEGORY));
        clear=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.clear",InputConstants.KEY_B,CATEGORY));
        ClientPlayNetworking.registerGlobalReceiver(EchoStatePayload.TYPE,(payload,context)->receive(payload));
        ClientTickEvents.END_CLIENT_TICK.register(PastEchoClient::tick);
        HudElementRegistry.addLast(PastEcho.id("status"),(graphics,delta)->PastEchoHud.extract(graphics));
        EntityRenderers.register(PastEchoEntities.ECHO,EchoEntityRenderer::new);
    }
    private static void receive(EchoStatePayload payload){state=payload.state();totalTicks=state==EchoState.READY?READY_TICKS:payload.ticks();ticksLeft=totalTicks;}
    private static void tick(Minecraft client){
        if(client.getConnection()==null){state=EchoState.IDLE;return;}
        while(record.consumeClick())client.getConnection().sendCommand("pastecho record");
        while(replay.consumeClick())client.getConnection().sendCommand("pastecho replay");
        while(clear.consumeClick())client.getConnection().sendCommand("pastecho clear");
        if(ticksLeft>0&&!client.isPaused())ticksLeft--;
    }
}
