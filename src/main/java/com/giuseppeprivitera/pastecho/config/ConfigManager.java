package com.giuseppeprivitera.pastecho.config;

import com.giuseppeprivitera.pastecho.PastEcho;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH=FabricLoader.getInstance().getConfigDir().resolve("pastecho.json");
    private static volatile PastEchoConfig config=new PastEchoConfig();
    private ConfigManager(){}
    public static PastEchoConfig get(){return config;}
    public static synchronized void load(){
        try{
            if(Files.notExists(PATH)){config=new PastEchoConfig();save();return;}
            PastEchoConfig loaded=GSON.fromJson(Files.readString(PATH,StandardCharsets.UTF_8),PastEchoConfig.class);
            if(loaded==null)throw new IOException("Empty configuration");
            loaded.validate();config=loaded;save();
        }catch(Exception ex){
            try{if(Files.exists(PATH))Files.move(PATH,PATH.resolveSibling("pastecho.corrupt-"+Instant.now().toEpochMilli()+".json"),StandardCopyOption.REPLACE_EXISTING);}catch(IOException backup){PastEcho.LOGGER.error("Could not back up corrupt config",backup);}
            config=new PastEchoConfig();save();PastEcho.LOGGER.error("Invalid Past Echo config; defaults restored",ex);
        }
    }
    private static void save(){try{Files.createDirectories(PATH.getParent());Files.writeString(PATH,GSON.toJson(config),StandardCharsets.UTF_8);}catch(IOException ex){PastEcho.LOGGER.error("Could not save config",ex);}}
}
