package com.giuseppeprivitera.pastecho.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class PastEchoHud {
    private PastEchoHud(){}
    static void extract(GuiGraphicsExtractor graphics){
        Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.gui.hud.isHidden())return;
        int x=12,y=12,w=112,h=23,ticks=PastEchoClient.ticksLeft;String seconds=String.format("%.1f",ticks/20f);
        float progress=PastEchoClient.totalTicks>0?ticks/(float)PastEchoClient.totalTicks:0;int color=0xAA16303D;Component text=null;
        switch(PastEchoClient.state){
            case RECORDING->{text=Component.translatable("hud.pastecho.recording",seconds);color=0xCC651D2B;}
            case REPLAYING->{text=Component.translatable("hud.pastecho.replaying");color=0xCC23445A;}
            case COOLDOWN->{text=Component.translatable("hud.pastecho.cooldown",seconds);color=0xCC5B426E;}
            case READY->{if(ticks>0){text=Component.translatable("hud.pastecho.ready");progress=1;}}
            case IDLE->{}
        }
        if(text==null)return;graphics.fill(x,y,x+w,y+h,0xB0101820);graphics.fill(x,y+h-3,x+(int)(w*Math.max(0,Math.min(1,progress))),y+h,color);graphics.text(mc.font,text,x+8,y+7,0xFFEAF7FF,true);
    }
}