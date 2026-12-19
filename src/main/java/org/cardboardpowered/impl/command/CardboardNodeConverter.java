package org.cardboardpowered.impl.command;

import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.Map;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;

import io.papermc.paper.command.brigadier.argument.CardboardVanillaArgumentProvider;
import io.papermc.paper.command.brigadier.argument.CardboardWrappedArgumentCommandNode;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;

/**
 * Converts a command tree built against the Paper API into one the vanilla dispatcher (and the
 * vanilla tree serializer that sends it to clients) understands. This is what Paper's
 * {@code ApiMirrorRootNode} does, without Paper's patched Brigadier node fields.
 *
 * <ul>
 *   <li>{@link CustomArgumentType}: sent to the client as its native type, parsed with the plugin's type.</li>
 *   <li>Cardboard's wrapped vanilla types (e.g. {@code ArgumentTypes.player()}): same.</li>
 *   <li>Types vanilla already recognizes (primitives, strings): copied as-is.</li>
 *   <li>Anything else is rejected, as it would crash when the tree is sent to a client.</li>
 * </ul>
 */
public final class CardboardNodeConverter {

    private final Map<CommandNode<?>, CommandNode<CommandSourceStack>> converted = new IdentityHashMap<>();
    private final RootCommandNode<CommandSourceStack> vanillaRoot;

    private CardboardNodeConverter(RootCommandNode<CommandSourceStack> vanillaRoot) {
        this.vanillaRoot = vanillaRoot;
    }

    @SuppressWarnings("unchecked")
    public static LiteralCommandNode<CommandSourceStack> convert(LiteralCommandNode<?> node, RootCommandNode<CommandSourceStack> vanillaRoot) {
        return (LiteralCommandNode<CommandSourceStack>) new CardboardNodeConverter(vanillaRoot).convertNode((CommandNode<CommandSourceStack>) node);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private CommandNode<CommandSourceStack> convertNode(CommandNode<CommandSourceStack> pure) {
        if (pure instanceof RootCommandNode) return this.vanillaRoot;

        CommandNode<CommandSourceStack> done = this.converted.get(pure);
        if (done != null) return done;

        CommandNode<CommandSourceStack> result;
        if (pure instanceof LiteralCommandNode) {
            result = this.simple(pure);
        } else if (pure instanceof ArgumentCommandNode<CommandSourceStack, ?> arg) {
            ArgumentType<?> type = arg.getType();

            if (type instanceof CustomArgumentType<?, ?> custom) {
                SuggestionProvider suggestions = null;
                try {
                    Method m = custom.getClass().getMethod("listSuggestions", CommandContext.class, SuggestionsBuilder.class);
                    if (m.getDeclaringClass() != CustomArgumentType.class) suggestions = custom::listSuggestions;
                } catch (NoSuchMethodException e) {
                    throw new IllegalStateException("Could not inspect custom argument type " + custom, e);
                }
                result = this.wrapped(arg, custom, custom.getNativeType(), suggestions);
            } else if (type instanceof CardboardVanillaArgumentProvider.NativeWrapperArgumentType<?, ?> wrapper) {
                result = this.wrapped(arg, wrapper, wrapper.nativeNmsArgumentType(), null);
            } else if (ArgumentTypeInfos.isClassRecognized(type.getClass())) {
                result = this.simple(pure);
            } else {
                throw new IllegalArgumentException("Unknown argument type " + type.getClass().getName()
                        + " in command node '" + pure.getName() + "'. Wrap it in a CustomArgumentType.");
            }
        } else {
            throw new IllegalArgumentException("Don't know how to convert command node " + pure.getClass().getName());
        }

        // Remember it before the children, so cyclic redirects terminate.
        this.converted.put(pure, result);
        for (CommandNode<CommandSourceStack> child : pure.getChildren())
            result.addChild(this.convertNode(child));

        return result;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private CommandNode<CommandSourceStack> wrapped(ArgumentCommandNode pure, ArgumentType pureType, ArgumentType nativeType, SuggestionProvider typeSuggestions) {
        // A suggestion provider set on the node itself wins over the one from the argument type.
        SuggestionProvider suggestions = pure.getCustomSuggestions() != null ? pure.getCustomSuggestions() : typeSuggestions;
        CommandNode redirect = pure.getRedirect() == null ? null : this.convertNode(pure.getRedirect());

        // A CustomArgumentType's native type may itself be one of Cardboard's wrapped vanilla types
        // (e.g. ArgumentTypes.player()); the client and the tree serializer need the plain vanilla type.
        if (nativeType instanceof CardboardVanillaArgumentProvider.NativeWrapperArgumentType<?, ?> wrapper)
            nativeType = wrapper.nativeNmsArgumentType();

        return new CardboardWrappedArgumentCommandNode<>(pure.getName(), pureType, nativeType, pure.getCommand(),
                pure.getRequirement(), redirect, pure.getRedirectModifier(), pure.isFork(), suggestions);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private CommandNode<CommandSourceStack> simple(CommandNode<CommandSourceStack> node) {
        return (CommandNode<CommandSourceStack>) node.createBuilder()
                .forward(node.getRedirect() == null ? null : this.convertNode(node.getRedirect()), node.getRedirectModifier(), node.isFork())
                .build();
    }
}
