package com.giuseppeprivitera.pastecho;

import com.giuseppeprivitera.pastecho.command.PastEchoCommands;
import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.PastEchoEntities;
import com.giuseppeprivitera.pastecho.recording.RecordingManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
        ServerTickEvents.END_SERVER_TICK.register(RecordingManager::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->RecordingManager.cleanup(handler.getPlayer()));
        UseBlockCallback.EVENT.register((player,level,hand,hit)->{if(!level.isClientSide()&&player instanceof ServerPlayer serverPlayer)RecordingManager.recordInteraction(serverPlayer,hit);return InteractionResult.PASS;});
        CommandRegistrationCallback.EVENT.register((dispatcher,registryAccess,environment)->PastEchoCommands.register(dispatcher));
        LOGGER.info("Past Echo 1.0.0 initialized");
    }
}
