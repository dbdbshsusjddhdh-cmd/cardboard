package org.cardboardpowered.mixin.commands;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.spongepowered.asm.mixin.Mixin;
import org.cardboardpowered.bridge.commands.CommandSourceBridge;

@Mixin(CommandSource.class)
public interface CommandSourceMixin extends CommandSourceBridge {

	// @Override
	// public CommandSender getBukkitSender(ServerCommandSource source);

	@Override
	default CommandSender getBukkitSender(CommandSourceStack source) {
		if (source.isPlayer()) {
			// Cardboard Note: Redirect ServerPlayerEntity$3 to ServerPlayerEntity
			return ( (CommandSourceBridge) source.getPlayer() ).getBukkitSender(source);
		}

		if (null != source.entity) {
			return ( (CommandSourceBridge) source.getEntity() ).getBukkitSender(source);
		}
			
		CommandSource output = source.source;

		// The console has no entity behind it, so it never reached the branches above.
		// CommandSource.NULL is the dummy source vanilla uses to test whether a command node is restricted
		// while building the command tree for a client. There is no real sender behind it: use the console.
		if (output == net.minecraft.commands.CommandSource.NULL)
				return org.bukkit.craftbukkit.CraftServer.INSTANCE.getConsoleSender();

		if (output instanceof net.minecraft.server.MinecraftServer)
			return org.bukkit.craftbukkit.CraftServer.INSTANCE.getConsoleSender();

		// Memic Default Error
		String msg1 = " does not define or inherit an implementation of the resolved method 'org.bukkit.command.CommandSender";
		String msg2 = " getBukkitSender(net.minecraft.class_2168/ServerCommandSource)' of interface IMixinCommandOutput.";
		throw new AbstractMethodError(
				"Receiver class " + output.getClass().getName() + msg1 +  msg2
		);
	}

}