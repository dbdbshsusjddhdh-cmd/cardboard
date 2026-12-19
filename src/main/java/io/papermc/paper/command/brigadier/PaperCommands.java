package io.papermc.paper.command.brigadier;

import java.util.Collection;
import java.util.Set;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;

import io.papermc.paper.plugin.configuration.PluginMeta;

import org.cardboardpowered.impl.command.CardboardCommands;

/**
 * Stand-in for Paper's {@code PaperCommands} singleton. Some plugins (TheBrewingProject's
 * {@code SketchyCommandInjector}) reach it reflectively through {@code PaperCommands.INSTANCE} and
 * call {@code setValid()} / {@code invalidate()}, so those must exist and be public.
 * Everything else is forwarded to the current {@link CardboardCommands}.
 */
public final class PaperCommands implements Commands {

    public static final PaperCommands INSTANCE = new PaperCommands();

    private volatile CardboardCommands delegate;

    private PaperCommands() {
    }

    /** Called by Cardboard whenever it builds a fresh registrar for the COMMANDS lifecycle event. */
    public void setDelegate(CardboardCommands delegate) {
        this.delegate = delegate;
    }

    public void setValid() {
    }

    public void invalidate() {
    }

    private CardboardCommands d() {
        CardboardCommands current = this.delegate;
        if (current == null) throw new IllegalStateException("Commands are not available yet");
        return current;
    }

    @Override
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return d().getDispatcher();
    }

    @Override
    public Set<String> register(LiteralCommandNode<CommandSourceStack> node, String description, Collection<String> aliases) {
        return d().register(node, description, aliases);
    }

    @Override
    public Set<String> register(PluginMeta meta, LiteralCommandNode<CommandSourceStack> node, String description, Collection<String> aliases) {
        return d().register(meta, node, description, aliases);
    }

    @Override
    public Set<String> registerWithFlags(PluginMeta meta, LiteralCommandNode<CommandSourceStack> node, String description,
                                         Collection<String> aliases, Set<CommandRegistrationFlag> flags) {
        return d().registerWithFlags(meta, node, description, aliases, flags);
    }

    @Override
    public Set<String> register(String label, String description, Collection<String> aliases, BasicCommand basicCommand) {
        return d().register(label, description, aliases, basicCommand);
    }

    @Override
    public Set<String> register(PluginMeta meta, String label, String description, Collection<String> aliases, BasicCommand basicCommand) {
        return d().register(meta, label, description, aliases, basicCommand);
    }
}
