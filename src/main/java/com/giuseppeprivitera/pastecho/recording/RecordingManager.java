package com.giuseppeprivitera.pastecho.recording;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.giuseppeprivitera.pastecho.interaction.InteractionReplayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.BlockHitResult;

public final class RecordingManager {
    private static final Map<UUID,PlayerRecordingState> STATES=new HashMap<>();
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
        RecordedFrame first=s.timeline().frames().getFirst();EchoEntity echo=new EchoEntity(PastEchoEntities.ECHO,player.level());echo.setOwner(player.getUUID());apply(echo,first);echo.setCustomName(Component.translatable("entity.pastecho.echo.name",player.getName()));echo.setCustomNameVisible(ConfigManager.get().showOwnerName);
        player.level().addFreshEntity(echo);s.beginReplay(echo);grant(player,"me_myself_and_yesterday","impossible");message(player,"replay_started");
        player.level().playSound(null,echo.blockPosition(),SoundEvents.ALLAY_AMBIENT_WITH_ITEM,SoundSource.PLAYERS,.6f,.8f);
    }
    public static void clear(ServerPlayer player){if(!permit(player))return;state(player).clear();message(player,"cleared");}
    public static void cleanup(ServerPlayer player){PlayerRecordingState removed=STATES.remove(player.getUUID());if(removed!=null)removed.clear();}
    public static void resetCooldown(ServerPlayer player){state(player).resetCooldown();message(player,"cooldown_reset");}
    public static void tick(MinecraftServer server){
        int maxFrames=ConfigManager.get().maxRecordingSeconds*20;
        for(ServerPlayer player:server.getPlayerList().getPlayers()){
            PlayerRecordingState s=state(player);if(s.markTutorialShown())player.sendSystemMessage(Component.translatable("message.pastecho.tutorial"));s.refresh(player.level().getGameTime());
            if(!player.isAlive()){s.clear();continue;}
            if(s.state()==EchoState.RECORDING){
                if(player.level().dimension()!=s.dimension()){s.clear();message(player,"dimension_changed");continue;}
                if(player.position().distanceToSqr(s.origin())>ConfigManager.get().maxRecordingDistance*ConfigManager.get().maxRecordingDistance){s.clear();message(player,"too_far");continue;}
                var v=player.getDeltaMovement();
                RecordedFrame frame=new RecordedFrame(player.getX(),player.getY(),player.getZ(),player.getYRot(),player.getXRot(),player.getYHeadRot(),v.x,v.y,v.z,player.onGround(),player.isCrouching(),player.isSprinting(),player.isSwimming(),player.isFallFlying(),player.isJumping(),InteractionHand.MAIN_HAND,player.getInventory().getSelectedSlot(),player.swinging,player.isUsingItem(),player.getPose(),player.level().dimension());
                if(!s.timeline().addFrame(frame,maxFrames)){stop(player);}
            }else if(s.state()==EchoState.REPLAYING){tickReplay(player,s);}
        }
    }
    private static void tickReplay(ServerPlayer owner,PlayerRecordingState s){
        EchoEntity echo=s.echo();RecordedTimeline timeline=s.timeline();int tick=s.advanceReplay();
        if(echo==null||echo.isRemoved()||timeline==null||owner.level().dimension()!=timeline.dimension()||tick>=timeline.durationTicks()){finish(owner,s);return;}
        RecordedFrame frame=timeline.frames().get(tick);apply(echo,frame);
        for(RecordedAction action:timeline.actions())if(action.tick()==tick&&owner.level() instanceof ServerLevel level){boolean activated=InteractionReplayer.replay(level,action,echo.getX(),echo.getY(),echo.getZ());if(activated&&owner.position().distanceToSqr(action.position().getCenter())>=64)grant(owner,"two_places_at_once","impossible");if(activated&&action.type()==RecordedActionType.DOOR&&owner.position().distanceToSqr(action.position().getCenter())<=4)grant(owner,"perfect_timing","impossible");}
        if(ConfigManager.get().trailParticles&&!ConfigManager.get().reduceEffects&&tick%3==0&&owner.level() instanceof ServerLevel level)level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,echo.getX(),echo.getY()+1,echo.getZ(),1,.08,.2,.08,0);
    }
    private static void finish(ServerPlayer owner,PlayerRecordingState s){EchoEntity echo=s.echo();if(echo!=null&&!echo.isRemoved()){if(owner.level() instanceof ServerLevel level&&!ConfigManager.get().reduceEffects)level.sendParticles(ParticleTypes.POOF,echo.getX(),echo.getY()+1,echo.getZ(),12,.25,.7,.25,.02);echo.discard();}s.finishReplay(owner.level().getGameTime(),ConfigManager.get().replayCooldownSeconds*20);message(owner,"replay_finished");}
    private static void apply(EchoEntity echo,RecordedFrame f){echo.setPos(f.x(),f.y(),f.z());echo.setYRot(f.yaw());echo.setXRot(f.pitch());echo.setYHeadRot(f.headYaw());echo.setYBodyRot(f.yaw());echo.setDeltaMovement(f.velocity());echo.setShiftKeyDown(f.crouching());echo.setSprinting(f.sprinting());echo.setSwimming(f.swimming());echo.setPose(f.pose());if(f.swinging())echo.swing(f.mainHand());}
    public static void recordInteraction(ServerPlayer player,BlockHitResult hit){
        PlayerRecordingState s=state(player);if(s.state()!=EchoState.RECORDING||s.timeline()==null)return;var state=player.level().getBlockState(hit.getBlockPos());RecordedActionType type=null;
        if(state.getBlock() instanceof ButtonBlock)type=RecordedActionType.BUTTON;else if(state.getBlock() instanceof LeverBlock)type=RecordedActionType.LEVER;else if(state.getBlock() instanceof DoorBlock)type=RecordedActionType.DOOR;else if(state.getBlock() instanceof TrapDoorBlock)type=RecordedActionType.TRAPDOOR;else if(state.getBlock() instanceof FenceGateBlock)type=RecordedActionType.FENCE_GATE;
        if(type!=null)s.timeline().addAction(new RecordedAction(s.timeline().durationTicks(),type,hit.getBlockPos().immutable(),BuiltInRegistries.BLOCK.getKey(state.getBlock()),player.level().dimension()));
    }
    private static void grant(ServerPlayer player,String path,String criterion){var advancement=((ServerLevel)player.level()).getServer().getAdvancements().get(PastEcho.id(path));if(advancement!=null)player.getAdvancements().award(advancement,criterion);}
    private static void message(ServerPlayer player,String key){player.sendOverlayMessage(Component.translatable("message.pastecho."+key));}
}
