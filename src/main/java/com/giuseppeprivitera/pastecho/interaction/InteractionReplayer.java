package com.giuseppeprivitera.pastecho.interaction;

import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.config.PastEchoConfig;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.recording.RecordedAction;
import com.giuseppeprivitera.pastecho.recording.RecordedActionType;
import com.giuseppeprivitera.pastecho.recording.RecordingManager;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Repeats one recorded action in the world, under the same limits its owner would have. */
public final class InteractionReplayer {
    private static final double REACH_SQUARED=36.0;
    private InteractionReplayer(){}

    public static boolean replay(ServerLevel level,RecordedAction action,EchoEntity echo,ServerPlayer owner){
        if(level.dimension()!=action.dimension())return false;
        if(action.hand()!=null){
            RecordingManager.equip(echo,action.hand()==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND,action.item());
            RecordingManager.swing(echo,action.hand());
        }
        return switch(action.type()){
            case USE_ITEM,SWING_ONLY->true;
            case ATTACK_ENTITY->attack(level,action,echo,owner);
            case BREAK_BLOCK->canReach(level,action,echo)&&canEdit(level,action.position(),owner)&&breakBlock(level,action,echo,owner);
            case PLACE_BLOCK->canReach(level,action,echo)&&canEdit(level,action.position(),owner)&&placeBlock(level,action,echo,owner);
            case BUTTON,LEVER,DOOR,TRAPDOOR,FENCE_GATE->canReach(level,action,echo)&&owner.mayInteract(level,action.position())&&useBlock(level,action,echo);
        };
    }

    private static boolean canReach(ServerLevel level,RecordedAction action,EchoEntity echo){
        BlockPos pos=action.position();
        return pos!=null&&level.hasChunk(pos.getX()>>4,pos.getZ()>>4)&&pos.distToCenterSqr(echo.position())<=REACH_SQUARED;
    }
    /** Adventure mode, spectators and spawn protection apply to the echo as well. */
    private static boolean canEdit(ServerLevel level,BlockPos pos,ServerPlayer owner){return owner.mayBuild()&&!owner.isSpectator()&&owner.mayInteract(level,pos);}
    private static boolean isExpected(BlockState state,RecordedAction action){return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(action.expectedBlock());}

    private static boolean attack(ServerLevel level,RecordedAction action,EchoEntity echo,ServerPlayer owner){
        if(!(level.getEntity(action.targetEntity()) instanceof LivingEntity target)||!target.isAlive()||target.distanceToSqr(echo)>REACH_SQUARED)return false;
        float damage=(float)owner.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return target.hurtServer(level,level.damageSources().playerAttack(owner),Math.max(1.0f,damage));
    }

    private static boolean breakBlock(ServerLevel level,RecordedAction action,EchoEntity echo,ServerPlayer owner){
        BlockPos pos=action.position();BlockState state=level.getBlockState(pos);
        if(!isExpected(state,action)||state.getDestroySpeed(level,pos)<0&&!owner.hasInfiniteMaterials())return false;
        BlockEntity blockEntity=level.getBlockEntity(pos);
        if(!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level,owner,pos,state,blockEntity))return false;
        ItemStack tool=action.item();
        boolean drops=!owner.hasInfiniteMaterials()&&(!state.requiresCorrectToolForDrops()||tool.isCorrectToolForDrops(state));
        if(!level.destroyBlock(pos,false,echo))return false;
        if(drops)Block.dropResources(state,level,pos,blockEntity,echo,tool);
        return true;
    }

    private static boolean placeBlock(ServerLevel level,RecordedAction action,EchoEntity echo,ServerPlayer owner){
        BlockPos pos=action.position();BlockState placed=action.placedState();
        if(placed==null||!echo.hasRecordedItem(action.item())||!level.getBlockState(pos).canBeReplaced())return false;
        if(!placed.canSurvive(level,pos)||!level.isUnobstructed(placed,pos,CollisionContext.empty()))return false;
        BlockPos otherHalf=otherHalf(placed,pos);
        if(otherHalf!=null&&!level.getBlockState(otherHalf).canBeReplaced())return false;
        ItemStack paid=ItemStack.EMPTY;
        if(ConfigManager.get().echoConsumesItems&&!owner.hasInfiniteMaterials()){
            paid=findOwned(owner,action.item());
            if(paid.isEmpty()){owner.sendOverlayMessage(Component.translatable("message.pastecho.missing_item",action.item().getHoverName()));return false;}
        }
        if(!level.setBlock(pos,placed,Block.UPDATE_ALL))return false;
        BlockEntity blockEntity=level.getBlockEntity(pos);
        if(blockEntity!=null){blockEntity.applyComponentsFromItemStack(action.item());blockEntity.setChanged();}
        placed.getBlock().setPlacedBy(level,pos,placed,echo,action.item());
        var sound=placed.getSoundType();level.playSound(null,pos,sound.getPlaceSound(),SoundSource.BLOCKS,(sound.getVolume()+1)/2,sound.getPitch()*.8f);
        paid.shrink(1);
        return true;
    }
    /** Doors, tall plants and beds also fill a second block. */
    private static BlockPos otherHalf(BlockState state,BlockPos pos){
        if(state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER?pos.above():pos.below();
        return state.getBlock() instanceof BedBlock?pos.relative(BedBlock.getConnectedDirection(state)):null;
    }
    private static ItemStack findOwned(ServerPlayer owner,ItemStack wanted){
        for(int i=0;i<owner.getInventory().getContainerSize();i++){ItemStack stack=owner.getInventory().getItem(i);if(!stack.isEmpty()&&ItemStack.isSameItemSameComponents(stack,wanted))return stack;}
        return ItemStack.EMPTY;
    }

    /** Uses the vanilla lever, button and door code, so the block they are attached to is powered too. */
    private static boolean useBlock(ServerLevel level,RecordedAction action,EchoEntity echo){
        BlockPos pos=action.position();BlockState state=level.getBlockState(pos);PastEchoConfig cfg=ConfigManager.get();
        if(!isExpected(state,action))return false;
        if(action.type()==RecordedActionType.LEVER&&cfg.allowLevers&&state.getBlock() instanceof LeverBlock lever){lever.pull(state,level,pos,null);return true;}
        if(action.type()==RecordedActionType.BUTTON&&cfg.allowButtons&&state.getBlock() instanceof ButtonBlock button&&!state.getValue(BlockStateProperties.POWERED)){button.press(state,level,pos,null);return true;}
        if(action.type()==RecordedActionType.DOOR&&cfg.allowDoors&&state.getBlock() instanceof DoorBlock door&&door.type().canOpenByHand()){door.setOpen(echo,level,state,pos,!state.getValue(BlockStateProperties.OPEN));return true;}
        if(action.type()==RecordedActionType.TRAPDOOR&&cfg.allowTrapdoors&&!state.is(Blocks.IRON_TRAPDOOR))return toggle(level,pos,state,SoundEvents.WOODEN_TRAPDOOR_OPEN,SoundEvents.WOODEN_TRAPDOOR_CLOSE);
        if(action.type()==RecordedActionType.FENCE_GATE&&cfg.allowFenceGates)return toggle(level,pos,state,SoundEvents.FENCE_GATE_OPEN,SoundEvents.FENCE_GATE_CLOSE);
        return false;
    }
    private static boolean toggle(ServerLevel level,BlockPos pos,BlockState state,SoundEvent open,SoundEvent close){
        if(!state.hasProperty(BlockStateProperties.OPEN))return false;
        BlockState next=state.cycle(BlockStateProperties.OPEN);level.setBlock(pos,next,Block.UPDATE_ALL);
        level.playSound(null,pos,next.getValue(BlockStateProperties.OPEN)?open:close,SoundSource.BLOCKS,1,1);
        return true;
    }
}
