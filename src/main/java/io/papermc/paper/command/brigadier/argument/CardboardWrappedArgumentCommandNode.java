package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;

/**
 * Port of Paper's {@code WrappedArgumentCommandNode}. The node is sent to clients as the vanilla
 * argument type ({@code nmsNativeType}), but parses with the API type, so the command's executor
 * receives the API value (for example a {@code PlayerSelectorArgumentResolver}).
 */
public class CardboardWrappedArgumentCommandNode<NMS, API> extends ArgumentCommandNode<CommandSourceStack, NMS> {

    private final ArgumentType<API> pureArgumentType;

    public CardboardWrappedArgumentCommandNode(
            String name,
            ArgumentType<API> pureArgumentType,
            ArgumentType<NMS> nmsNativeType,
            Command<CommandSourceStack> command,
            Predicate<CommandSourceStack> requirement,
            CommandNode<CommandSourceStack> redirect,
            RedirectModifier<CommandSourceStack> modifier,
            boolean forks,
            SuggestionProvider<CommandSourceStack> customSuggestions) {
        super(name, nmsNativeType, command, requirement, redirect, modifier, forks, customSuggestions);
        if (!ArgumentTypeInfos.isClassRecognized(nmsNativeType.getClass())) {
            throw new IllegalArgumentException("Unexpected argument type was passed: " + nmsNativeType.getClass()
                    + ". This should be a vanilla type!");
        }
        this.pureArgumentType = pureArgumentType;
    }

    // See ArgumentCommandNode#parse
    @Override
    public void parse(StringReader reader, CommandContextBuilder<CommandSourceStack> contextBuilder) throws CommandSyntaxException {
        int start = reader.getCursor();
        API result = this.pureArgumentType.parse(reader, contextBuilder.getSource());
        ParsedArgument<CommandSourceStack, API> parsed = new ParsedArgument<>(start, reader.getCursor(), result);

        contextBuilder.withArgument(this.getName(), parsed);
        contextBuilder.withNode(this, parsed.getRange());
    }
}
