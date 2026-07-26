package com.giuseppeprivitera.pastecho.interaction;

import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.recording.RecordedAction;
import com.giuseppeprivitera.pastecho.recording.RecordedActionType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class InteractionReplayer {
    private InteractionReplayer(){}
    public static boolean replay(ServerLevel level,RecordedAction action,double echoX,double echoY,double echoZ){
        if(level.dimension()!=action.dimension()||!level.hasChunk(action.position().getX() >> 4, action.position().getZ() >> 4))return false;
        if(action.position().distToCenterSqr(echoX,echoY,echoZ)>16.0)return false;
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
