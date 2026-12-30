package com.giuseppeprivitera.pastecho;

import com.giuseppeprivitera.pastecho.command.PastEchoCommands;
import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.giuseppeprivitera.pastecho.recording.RecordingManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import com.giuseppeprivitera.pastecho.network.EchoStatePayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PastEcho implements ModInitializer {
    public static final String MOD_ID="pastecho";
    public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
    public static Identifier id(String path){return Identifier.fromNamespaceAndPath(MOD_ID,path);}
    @Override public void onInitialize(){
        ConfigManager.load();PastEchoEntities.initialize();
        PayloadTypeRegistry.clientboundPlay().register(EchoStatePayload.TYPE,EchoStatePayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(RecordingManager::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->RecordingManager.cleanup(handler.getPlayer()));
        UseBlockCallback.EVENT.register((player,level,hand,hit)->{if(!level.isClientSide()&&player instanceof ServerPlayer serverPlayer)RecordingManager.recordInteraction(serverPlayer,hand,hit);return InteractionResult.PASS;});
        PlayerBlockBreakEvents.AFTER.register((level,player,pos,state,blockEntity)->{if(player instanceof ServerPlayer serverPlayer)RecordingManager.recordBlockBreak(serverPlayer,pos,state);});
        AttackBlockCallback.EVENT.register((player,level,hand,pos,direction)->{if(!level.isClientSide()&&player instanceof ServerPlayer serverPlayer)RecordingManager.recordSwing(serverPlayer,hand);return InteractionResult.PASS;});
        AttackEntityCallback.EVENT.register((player,level,hand,entity,hit)->{if(!level.isClientSide()&&player instanceof ServerPlayer serverPlayer)RecordingManager.recordAttack(serverPlayer,hand,entity);return InteractionResult.PASS;});
        UseItemCallback.EVENT.register((player,level,hand)->{if(!level.isClientSide()&&player instanceof ServerPlayer serverPlayer)RecordingManager.recordItemUse(serverPlayer,hand);return InteractionResult.PASS;});
        CommandRegistrationCallback.EVENT.register((dispatcher,registryAccess,environment)->PastEchoCommands.register(dispatcher));
        LOGGER.info("Past Echo {} initialized",FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString());
    }
}