package com.giuseppeprivitera.pastecho.recording;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.giuseppeprivitera.pastecho.interaction.InteractionReplayer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Inventory;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.giuseppeprivitera.pastecho.network.EchoStatePayload;

public final class RecordingManager {
    private static final Map<UUID,PlayerRecordingState> STATES=new HashMap<>();
    private static final List<PendingPlacement> PENDING_PLACEMENTS=new ArrayList<>();
    private record PendingPlacement(UUID player,int tick,BlockPos position,BlockState before,InteractionHand hand,net.minecraft.world.item.ItemStack item){}
    private RecordingManager(){}
    public static PlayerRecordingState state(ServerPlayer player){return STATES.computeIfAbsent(player.getUUID(),id->new PlayerRecordingState());}
    private static boolean permit(ServerPlayer player){if(!state(player).requestAllowed(System.currentTimeMillis())){player.sendOverlayMessage(Component.translatable("message.pastecho.rate_limited"));return false;}return true;}
    public static void toggleRecord(ServerPlayer player){if(!permit(player))return;PlayerRecordingState s=state(player);if(s.state()==EchoState.RECORDING)stop(player);else start(player);}
    public static void start(ServerPlayer player){
        PlayerRecordingState s=state(player);if(s.markTutorialShown())player.sendSystemMessage(Component.translatable("message.pastecho.tutorial"));s.refresh(player.level().getGameTime());
        if(s.state()==EchoState.REPLAYING||s.state()==EchoState.COOLDOWN||player.isSpectator()||!player.isAlive()){message(player,"invalid_state");return;}
        s.start(player.level().dimension(),player.position());grant(player,"an_echo_begins","achieved");message(player,"recording_started");
        player.level().playSound(null,player.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.55f,1.25f);
    }
    public static void stop(ServerPlayer player){PlayerRecordingState s=state(player);if(s.state()!=EchoState.RECORDING){message(player,"not_recording");return;}s.finish();message(player,s.state()==EchoState.READY?"recording_ready":"recording_empty");}
    public static void replay(ServerPlayer player){
        if(!permit(player))return;PlayerRecordingState s=state(player);if(s.markTutorialShown())player.sendSystemMessage(Component.translatable("message.pastecho.tutorial"));s.refresh(player.level().getGameTime());
        if(s.state()!=EchoState.READY||s.timeline()==null||!s.timeline().isValid()){message(player,"no_recording");return;}
        if(s.timeline().dimension()!=player.level().dimension()){s.clear();message(player,"dimension_changed");return;}
        RecordedFrame first=s.timeline().frames().getFirst();EchoEntity echo=new EchoEntity(PastEchoEntities.ECHO,player.level());echo.setOwner(player.getUUID());apply(echo,first,false);echo.setCustomName(Component.translatable("entity.pastecho.echo.name",player.getName()));echo.setCustomNameVisible(ConfigManager.get().showOwnerName);
        player.level().addFreshEntity(echo);s.beginReplay(echo);grant(player,"me_myself_and_yesterday","impossible");message(player,"replay_started");
        player.level().playSound(null,echo.blockPosition(),SoundEvents.ALLAY_AMBIENT_WITH_ITEM,SoundSource.PLAYERS,.6f,.8f);
    }
    public static void clear(ServerPlayer player){if(!permit(player))return;state(player).clear();message(player,"cleared");}
    public static void cleanup(ServerPlayer player){PlayerRecordingState removed=STATES.remove(player.getUUID());PENDING_PLACEMENTS.removeIf(p->p.player().equals(player.getUUID()));if(removed!=null)removed.clear();}
    public static void resetCooldown(ServerPlayer player){state(player).resetCooldown();message(player,"cooldown_reset");}
    public static void tick(MinecraftServer server){
        resolvePlacements(server);
        int maxFrames=ConfigManager.get().maxRecordingSeconds*20;
        for(ServerPlayer player:server.getPlayerList().getPlayers()){
            PlayerRecordingState s=state(player);if(s.markTutorialShown())player.sendSystemMessage(Component.translatable("message.pastecho.tutorial"));s.refresh(player.level().getGameTime());
            if(!player.isAlive()){s.clear();continue;}
            if(s.state()==EchoState.RECORDING){
                if(player.level().dimension()!=s.dimension()){s.clear();message(player,"dimension_changed");continue;}
                if(player.position().distanceToSqr(s.origin())>ConfigManager.get().maxRecordingDistance*ConfigManager.get().maxRecordingDistance){s.clear();message(player,"too_far");continue;}
                var v=player.getDeltaMovement();InteractionHand active=player.isUsingItem()?player.getUsedItemHand():InteractionHand.MAIN_HAND;
                RecordedFrame frame=new RecordedFrame(player.getX(),player.getY(),player.getZ(),player.getYRot(),player.getXRot(),player.getYHeadRot(),v.x,v.y,v.z,player.onGround(),player.isCrouching(),player.isSprinting(),player.isSwimming(),player.isFallFlying(),player.isJumping(),active,player.getInventory().getSelectedSlot(),player.isSwinging(),player.isUsingItem(),player.getMainHandItem().copy(),player.getOffhandItem().copy(),copyInventory(player),player.getPose(),player.level().dimension());
                if(!s.timeline().addFrame(frame,maxFrames))stop(player);
            }else if(s.state()==EchoState.REPLAYING)tickReplay(player,s);
        }
        for(ServerPlayer player:server.getPlayerList().getPlayers())sync(player,maxFrames);
    }
    /** The HUD only shows what the server says, so refused requests never leave a wrong status on screen. */
    private static void sync(ServerPlayer player,int maxFrames){
        PlayerRecordingState s=state(player);if(!s.needsSync()||!ServerPlayNetworking.canSend(player,EchoStatePayload.TYPE))return;
        int ticks=switch(s.state()){case RECORDING->maxFrames;case REPLAYING->s.timeline().durationTicks()-s.replayTick();case COOLDOWN->s.cooldownTicksLeft(player.level().getGameTime());default->0;};
        ServerPlayNetworking.send(player,new EchoStatePayload(s.state(),ticks));
    }
    private static List<net.minecraft.world.item.ItemStack> copyInventory(ServerPlayer player){List<net.minecraft.world.item.ItemStack> copy=new ArrayList<>();for(int i=0;i<player.getInventory().getContainerSize();i++)copy.add(player.getInventory().getItem(i).copy());copy.add(player.getOffhandItem().copy());return copy;}
    private static int actionTick(PlayerRecordingState state){return Math.max(0,state.timeline().durationTicks()-1);}
    private static void resolvePlacements(MinecraftServer server){
        for(PendingPlacement pending:List.copyOf(PENDING_PLACEMENTS)){
            ServerPlayer player=server.getPlayerList().getPlayer(pending.player());if(player==null)continue;PlayerRecordingState s=state(player);
            BlockState after=player.level().getBlockState(pending.position());
            if(s.state()==EchoState.RECORDING&&s.timeline()!=null&&!after.equals(pending.before())&&!after.isAir())s.timeline().addAction(new RecordedAction(pending.tick(),RecordedActionType.PLACE_BLOCK,pending.position(),BuiltInRegistries.BLOCK.getKey(pending.before().getBlock()),player.level().dimension(),pending.hand(),pending.item().copy(),after,null));
        }
        PENDING_PLACEMENTS.clear();
    }
    private static void tickReplay(ServerPlayer owner,PlayerRecordingState s){
        EchoEntity echo=s.echo();RecordedTimeline timeline=s.timeline();int tick=s.advanceReplay();
        if(echo==null||echo.isRemoved()||timeline==null||owner.level().dimension()!=timeline.dimension()||tick>=timeline.durationTicks()){finish(owner,s);return;}
        RecordedFrame frame=timeline.frames().get(tick);boolean startSwing=tick==0||!timeline.frames().get(tick-1).swinging();apply(echo,frame,startSwing);
        for(RecordedAction action:timeline.actions())if(action.tick()==tick&&owner.level() instanceof ServerLevel level){boolean activated=InteractionReplayer.replay(level,action,echo,owner);if(activated&&action.position()!=null&&owner.position().distanceToSqr(Vec3.atCenterOf(action.position()))>=64)grant(owner,"two_places_at_once","impossible");if(activated&&action.type()==RecordedActionType.DOOR&&owner.position().distanceToSqr(Vec3.atCenterOf(action.position()))<=4)grant(owner,"perfect_timing","impossible");}
    }
    private static void finish(ServerPlayer owner,PlayerRecordingState s){EchoEntity echo=s.echo();if(echo!=null&&!echo.isRemoved()){echo.discard();}s.finishReplay(owner.level().getGameTime(),ConfigManager.get().replayCooldownSeconds*20);message(owner,"replay_finished");}
    private static void apply(EchoEntity echo,RecordedFrame f,boolean startSwing){echo.setPos(f.x(),f.y(),f.z());echo.setYRot(f.yaw());echo.setXRot(f.pitch());echo.setYHeadRot(f.headYaw());echo.setYBodyRot(f.yaw());echo.setDeltaMovement(f.velocity());echo.setShiftKeyDown(f.crouching());echo.setSprinting(f.sprinting());echo.setSwimming(f.swimming());echo.setPose(f.pose());echo.setRecordedInventory(f.inventory());equip(echo,EquipmentSlot.MAINHAND,f.mainHandItem());equip(echo,EquipmentSlot.OFFHAND,f.offHandItem());
        Inventory.EQUIPMENT_SLOT_MAPPING.forEach((index,slot)->{if(slot.getType()==EquipmentSlot.Type.HUMANOID_ARMOR&&index<f.inventory().size())equip(echo,slot,f.inventory().get(index));});
        if(f.swinging()&&startSwing)swing(echo,f.activeHand());}
    public static void equip(EchoEntity echo,EquipmentSlot slot,net.minecraft.world.item.ItemStack item){if(!net.minecraft.world.item.ItemStack.matches(echo.getItemBySlot(slot),item))echo.setItemSlot(slot,item.copy());}
    public static void swing(EchoEntity echo,InteractionHand hand){echo.swing(hand,echo.getItemInHand(hand).getAttackAnimation(),true);}
    public static void recordInteraction(ServerPlayer player,InteractionHand hand,BlockHitResult hit){
        PlayerRecordingState s=state(player);if(s.state()!=EchoState.RECORDING||s.timeline()==null)return;BlockState blockState=player.level().getBlockState(hit.getBlockPos());RecordedActionType type=null;
        if(blockState.getBlock() instanceof ButtonBlock)type=RecordedActionType.BUTTON;else if(blockState.getBlock() instanceof LeverBlock)type=RecordedActionType.LEVER;else if(blockState.getBlock() instanceof DoorBlock)type=RecordedActionType.DOOR;else if(blockState.getBlock() instanceof TrapDoorBlock)type=RecordedActionType.TRAPDOOR;else if(blockState.getBlock() instanceof FenceGateBlock)type=RecordedActionType.FENCE_GATE;
        if(type!=null)s.timeline().addAction(RecordedAction.blockUse(actionTick(s),type,hit.getBlockPos().immutable(),BuiltInRegistries.BLOCK.getKey(blockState.getBlock()),player.level().dimension(),hand,player.getItemInHand(hand)));
        if(player.getItemInHand(hand).getItem() instanceof BlockItem){BlockPos target=blockState.canBeReplaced()?hit.getBlockPos():hit.getBlockPos().relative(hit.getDirection());PENDING_PLACEMENTS.add(new PendingPlacement(player.getUUID(),actionTick(s),target,player.level().getBlockState(target),hand,player.getItemInHand(hand).copy()));}
    }
    public static void recordBlockBreak(ServerPlayer player,BlockPos pos,BlockState state){PlayerRecordingState s=state(player);if(s.state()==EchoState.RECORDING&&s.timeline()!=null)s.timeline().addAction(new RecordedAction(actionTick(s),RecordedActionType.BREAK_BLOCK,pos.immutable(),BuiltInRegistries.BLOCK.getKey(state.getBlock()),player.level().dimension(),InteractionHand.MAIN_HAND,player.getMainHandItem().copy(),null,null));}
    public static void recordAttack(ServerPlayer player,InteractionHand hand,Entity target){PlayerRecordingState s=state(player);if(s.state()==EchoState.RECORDING&&s.timeline()!=null)s.timeline().addAction(new RecordedAction(actionTick(s),RecordedActionType.ATTACK_ENTITY,null,null,player.level().dimension(),hand,player.getItemInHand(hand).copy(),null,target.getUUID()));}
    public static void recordItemUse(ServerPlayer player,InteractionHand hand){PlayerRecordingState s=state(player);if(s.state()==EchoState.RECORDING&&s.timeline()!=null)s.timeline().addAction(new RecordedAction(actionTick(s),RecordedActionType.USE_ITEM,null,null,player.level().dimension(),hand,player.getItemInHand(hand).copy(),null,null));}
    public static void recordSwing(ServerPlayer player,InteractionHand hand){PlayerRecordingState s=state(player);if(s.state()==EchoState.RECORDING&&s.timeline()!=null)s.timeline().addAction(new RecordedAction(actionTick(s),RecordedActionType.SWING_ONLY,null,null,player.level().dimension(),hand,player.getItemInHand(hand).copy(),null,null));}
    private static void grant(ServerPlayer player,String path,String criterion){var advancement=((ServerLevel)player.level()).getServer().getAdvancements().get(PastEcho.id(path));if(advancement!=null)player.getAdvancements().award(advancement,criterion);}
    private static void message(ServerPlayer player,String key){player.sendOverlayMessage(Component.translatable("message.pastecho."+key));}
}