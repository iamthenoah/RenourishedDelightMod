package com.than00ber.renourisheddelight.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.command.ClearFoodCommand;
import com.than00ber.renourisheddelight.command.NutritionDecayCommand;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public final class CommandRegistry {

    public static void init() {
        CommandRegistrationEvent.EVENT.register(CommandRegistry::register);
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection selection) {
        dispatcher.register(Commands.literal(RenourishedDelightMod.MOD_ID)
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(ClearFoodCommand.build())
                .then(NutritionDecayCommand.build()));
    }
}
