package com.giuseppeprivitera.pastecho.echo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class EchoEntity extends Avatar {
    private static final EntityDataAccessor<String> OWNER=SynchedEntityData.defineId(EchoEntity.class,EntityDataSerializers.STRING);
    private final List<ItemStack> recordedInventory=new ArrayList<>();
    public EchoEntity(EntityType<? extends EchoEntity> type,Level level){super(type,level);setPermanentlyInvulnerable(true);noPhysics=false;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(OWNER,"");}
    public void setOwner(UUID id){entityData.set(OWNER,id.toString());}
    public UUID ownerId(){try{return UUID.fromString(entityData.get(OWNER));}catch(IllegalArgumentException ex){return new UUID(0,0);}}
    public void setRecordedInventory(List<ItemStack> items){recordedInventory.clear();for(ItemStack item:items)recordedInventory.add(item.copy());}
    public List<ItemStack> recordedInventory(){return recordedInventory.stream().map(ItemStack::copy).toList();}
    public boolean hasRecordedItem(ItemStack wanted){return wanted.isEmpty()||recordedInventory.stream().anyMatch(stack->ItemStack.isSameItemSameComponents(stack,wanted)&&stack.getCount()>0);}
    @Override public ResolvableProfile getProfile(){return ResolvableProfile.createUnresolved(ownerId());}
    @Override public boolean hurtServer(net.minecraft.server.level.ServerLevel level,DamageSource source,float amount){return false;}
    @Override public boolean isAttackable(){return false;}
    @Override public boolean canCollideWith(Entity other){return false;}
    @Override public boolean isPushable(){return false;}
    @Override protected void doPush(Entity other){}
    @Override public boolean canUsePortal(boolean allowPassengers){return false;}
    @Override public boolean shouldBeSaved(){return false;}
    @Override public HumanoidArm getMainArm(){return HumanoidArm.RIGHT;}
    @Override protected void readAdditionalSaveData(ValueInput input){}
    @Override protected void addAdditionalSaveData(ValueOutput output){}
}