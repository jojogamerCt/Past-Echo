package com.giuseppeprivitera.pastecho.interaction;

import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.recording.RecordedAction;
import com.giuseppeprivitera.pastecho.recording.RecordedActionType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class InteractionReplayer {
    private InteractionReplayer(){}
    public static boolean replay(ServerLevel level,RecordedAction action,EchoEntity echo,ServerPlayer owner){
        if(level.dimension()!=action.dimension())return false;
        if(action.hand()!=null){
            echo.setItemSlot(action.hand()==net.minecraft.world.InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND,action.item().copy());
            echo.swing(action.hand(),true);
        }
        if(action.type()==RecordedActionType.USE_ITEM||action.type()==RecordedActionType.SWING_ONLY)return true;
        if(action.type()==RecordedActionType.ATTACK_ENTITY){
            var target=level.getEntity(action.targetEntity());
            if(!(target instanceof LivingEntity living)||!living.isAlive()||target.distanceToSqr(echo)>36.0)return false;
            float damage=(float)owner.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            return living.hurtServer(level,level.damageSources().playerAttack(owner),Math.max(1.0f,damage));
        }
        if(action.position()==null||!level.hasChunk(action.position().getX()>>4,action.position().getZ()>>4)||action.position().distToCenterSqr(echo.position())>36.0)return false;
        if(action.type()==RecordedActionType.BREAK_BLOCK){
            BlockState state=level.getBlockState(action.position());
            if(!BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(action.expectedBlock()))return false;
            return level.destroyBlock(action.position(),true,echo);
        }
        if(action.type()==RecordedActionType.PLACE_BLOCK){
            if(action.placedState()==null||!echo.hasRecordedItem(action.item())||!level.getBlockState(action.position()).canBeReplaced())return false;
            return level.setBlock(action.position(),action.placedState(),Block.UPDATE_ALL);
        }
        BlockState state=level.getBlockState(action.position());
        if(!BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(action.expectedBlock()))return false;
        var cfg=ConfigManager.get();
        if(action.type()==RecordedActionType.LEVER&&cfg.allowLevers&&state.hasProperty(BlockStateProperties.POWERED)){
            level.setBlock(action.position(),state.cycle(BlockStateProperties.POWERED),Block.UPDATE_ALL);return true;
        }
        if(action.type()==RecordedActionType.BUTTON&&cfg.allowButtons&&state.hasProperty(BlockStateProperties.POWERED)&&!state.getValue(BlockStateProperties.POWERED)){
            level.setBlock(action.position(),state.setValue(BlockStateProperties.POWERED,true),Block.UPDATE_ALL);level.scheduleTick(action.position(),state.getBlock(),20);return true;
        }
        if((action.type()==RecordedActionType.DOOR&&cfg.allowDoors||action.type()==RecordedActionType.TRAPDOOR&&cfg.allowTrapdoors||action.type()==RecordedActionType.FENCE_GATE&&cfg.allowFenceGates)&&state.hasProperty(BlockStateProperties.OPEN)){
            level.setBlock(action.position(),state.cycle(BlockStateProperties.OPEN),Block.UPDATE_ALL);return true;
        }
        return false;
    }
}