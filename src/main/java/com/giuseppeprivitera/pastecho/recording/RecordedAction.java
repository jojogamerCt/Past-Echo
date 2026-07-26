package com.giuseppeprivitera.pastecho.recording;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record RecordedAction(int tick, RecordedActionType type, BlockPos position, Identifier expectedBlock,
                             ResourceKey<Level> dimension) { }
