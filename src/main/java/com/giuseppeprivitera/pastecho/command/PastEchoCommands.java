package com.giuseppeprivitera.pastecho.command;

import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.recording.RecordingManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public final class PastEchoCommands {
    private PastEchoCommands(){}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        var root=Commands.literal("pastecho")
            .then(Commands.literal("help").executes(c->success(c.getSource(),"command.pastecho.help")))
            .then(Commands.literal("record").executes(c->{RecordingManager.toggleRecord(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("stop").executes(c->{RecordingManager.stop(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("replay").executes(c->{RecordingManager.replay(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("clear").executes(c->{RecordingManager.clear(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("status").executes(c->{var s=RecordingManager.state(c.getSource().getPlayerOrException());c.getSource().sendSuccess(()->Component.translatable("command.pastecho.status",s.state().name(),s.timeline()==null?0:s.timeline().durationTicks()),false);return 1;}))
            .then(Commands.literal("cooldown").requires(PastEchoCommands::admin).then(Commands.literal("reset").then(Commands.argument("player",EntityArgument.player()).executes(c->{RecordingManager.resetCooldown(EntityArgument.getPlayer(c,"player"));return 1;}))))
            .then(Commands.literal("config").requires(PastEchoCommands::admin).then(Commands.literal("reload").executes(c->{ConfigManager.load();return success(c.getSource(),"command.pastecho.config_reloaded");})))
            .then(Commands.literal("debug").requires(PastEchoCommands::admin)
                .then(Commands.literal("on").executes(c->{ConfigManager.get().debugLogging=true;return success(c.getSource(),"command.pastecho.debug_on");}))
                .then(Commands.literal("off").executes(c->{ConfigManager.get().debugLogging=false;return success(c.getSource(),"command.pastecho.debug_off");})));
        dispatcher.register(root);
    }
    private static boolean admin(CommandSourceStack source){return source.permissions().hasPermission(Permissions.COMMANDS_ADMIN);}
    private static int success(CommandSourceStack source,String key){source.sendSuccess(()->Component.translatable(key),false);return 1;}
}
