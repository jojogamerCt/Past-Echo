package com.giuseppeprivitera.pastecho.recording;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record RecordedFrame(double x, double y, double z, float yaw, float pitch, float headYaw,
                            double velocityX, double velocityY, double velocityZ, boolean onGround,
                            boolean crouching, boolean sprinting, boolean swimming, boolean fallFlying,
                            boolean jumping, InteractionHand activeHand, int selectedSlot, boolean swinging,
                            boolean usingItem, ItemStack mainHandItem, ItemStack offHandItem,
                            List<ItemStack> inventory, Pose pose, ResourceKey<Level> dimension) {
    public RecordedFrame { inventory=List.copyOf(inventory); }
    public Vec3 position(){return new Vec3(x,y,z);}
    public Vec3 velocity(){return new Vec3(velocityX,velocityY,velocityZ);}
    public static RecordedFrame interpolate(RecordedFrame a,RecordedFrame b,double alpha){
        double t=Math.max(0.0,Math.min(1.0,alpha));
        return new RecordedFrame(lerp(a.x,b.x,t),lerp(a.y,b.y,t),lerp(a.z,b.z,t),angle(a.yaw,b.yaw,t),
                angle(a.pitch,b.pitch,t),angle(a.headYaw,b.headYaw,t),lerp(a.velocityX,b.velocityX,t),
                lerp(a.velocityY,b.velocityY,t),lerp(a.velocityZ,b.velocityZ,t),t<.5?a.onGround:b.onGround,
                t<.5?a.crouching:b.crouching,t<.5?a.sprinting:b.sprinting,t<.5?a.swimming:b.swimming,
                t<.5?a.fallFlying:b.fallFlying,t<.5?a.jumping:b.jumping,t<.5?a.activeHand:b.activeHand,
                t<.5?a.selectedSlot:b.selectedSlot,t<.5?a.swinging:b.swinging,t<.5?a.usingItem:b.usingItem,
                t<.5?a.mainHandItem:b.mainHandItem,t<.5?a.offHandItem:b.offHandItem,
                t<.5?a.inventory:b.inventory,t<.5?a.pose:b.pose,a.dimension);
    }
    private static double lerp(double a,double b,double t){return a+(b-a)*t;}
    private static float angle(float a,float b,double t){float d=((b-a+540f)%360f)-180f;return a+d*(float)t;}
}