package com.giuseppeprivitera.pastecho.recording;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public record RecordedAction(int tick, RecordedActionType type, BlockPos position, Identifier expectedBlock,
                             ResourceKey<Level> dimension, InteractionHand hand, ItemStack item,
                             BlockState placedState, UUID targetEntity) {
    public static RecordedAction blockUse(int tick, RecordedActionType type, BlockPos position,
                                          Identifier expectedBlock, ResourceKey<Level> dimension,
                                          InteractionHand hand, ItemStack item) {
        return new RecordedAction(tick,type,position,expectedBlock,dimension,hand,item.copy(),null,null);
    }
}