package com.giuseppeprivitera.pastecho.client;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class PastEchoClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(PastEcho.id("controls"));
    private static KeyMapping record,replay,clear;
    static int recordingTicks=-1,replayTicks=-1,readyTicks=-1;
    @Override public void onInitializeClient(){
        record=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.record",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,CATEGORY));
        replay=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.replay",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_V,CATEGORY));
        clear=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pastecho.clear",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(PastEchoClient::tick);
        HudElementRegistry.addLast(PastEcho.id("status"),(graphics,delta)->PastEchoHud.extract(graphics));
        EntityRenderers.register(PastEchoEntities.ECHO,EchoEntityRenderer::new);
    }
    private static void tick(Minecraft client){
        if(client.getConnection()==null)return;
        while(record.consumeClick()){client.getConnection().sendCommand("pastecho record");if(recordingTicks<0){recordingTicks=200;readyTicks=-1;}else{readyTicks=200;recordingTicks=-1;}}
        while(replay.consumeClick()){client.getConnection().sendCommand("pastecho replay");replayTicks=200;}
        while(clear.consumeClick()){client.getConnection().sendCommand("pastecho clear");recordingTicks=replayTicks=readyTicks=-1;}
        if(recordingTicks>=0&&--recordingTicks<0)readyTicks=200;
        if(replayTicks>=0)--replayTicks;
    }
}
