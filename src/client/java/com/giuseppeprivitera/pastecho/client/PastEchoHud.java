package com.giuseppeprivitera.pastecho.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class PastEchoHud {
    private PastEchoHud(){}
    static void extract(GuiGraphicsExtractor graphics){
        Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.options.hideGui)return;
        int x=12,y=12,w=112,h=23;Component text=null;float progress=0;int color=0xAA16303D;
        if(PastEchoClient.recordingTicks>=0){text=Component.translatable("hud.pastecho.recording",String.format("%.1f",PastEchoClient.recordingTicks/20f));progress=PastEchoClient.recordingTicks/200f;color=0xCC651D2B;}
        else if(PastEchoClient.replayTicks>=0){text=Component.translatable("hud.pastecho.replaying");progress=PastEchoClient.replayTicks/200f;color=0xCC23445A;}
        else if(PastEchoClient.cooldownTicks>=0){text=Component.translatable("hud.pastecho.cooldown",String.format("%.1f",PastEchoClient.cooldownTicks/20f));progress=PastEchoClient.cooldownTicks/240f;color=0xCC5B426E;}
        else if(PastEchoClient.readyTicks>=0){text=Component.translatable("hud.pastecho.ready");progress=1;}
        if(text==null)return;graphics.fill(x,y,x+w,y+h,0xB0101820);graphics.fill(x,y+h-3,x+(int)(w*Math.max(0,Math.min(1,progress))),y+h,color);graphics.text(mc.font,text,x+8,y+7,0xFFEAF7FF,true);
    }
}