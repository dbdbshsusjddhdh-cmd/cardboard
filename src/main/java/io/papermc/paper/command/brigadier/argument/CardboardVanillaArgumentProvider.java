package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import io.papermc.paper.command.brigadier.argument.predicate.BlockInWorldPredicate;
import io.papermc.paper.command.brigadier.argument.predicate.ItemStackPredicate;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;
import io.papermc.paper.command.brigadier.argument.resolvers.AngleResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnBlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.ColumnFinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.RotationResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.GameMode;
import org.bukkit.HeightMap;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.EntityArgument;
import org.bukkit.entity.Player;
import org.cardboardpowered.bridge.world.entity.EntityBridge;

/**
 * Cardboard's implementation of Paper's {@link VanillaArgumentProvider}, loaded through
 * {@code META-INF/services}. Without it every call to {@code ArgumentTypes.*} throws
 * {@code NoSuchElementException}, which makes any plugin that builds a Brigadier command with
 * such arguments (TheBrewingProject, for example) fail in its {@code LifecycleEvents.COMMANDS} handler.
 *
 * <p>Only the entity / player selectors are implemented so far. Everything else throws
 * {@link UnsupportedOperationException} with the name of the missing argument, so it is obvious what to add next.
 */
public class CardboardVanillaArgumentProvider implements VanillaArgumentProvider {

    private static UnsupportedOperationException unsupported(String name) {
        return new UnsupportedOperationException("Cardboard does not implement ArgumentTypes." + name + "() yet");
    }

    private static org.bukkit.entity.Entity bukkit(net.minecraft.world.entity.Entity entity) {
        return ((EntityBridge) entity).getBukkitEntity();
    }

    private static net.minecraft.commands.CommandSourceStack nms(io.papermc.paper.command.brigadier.CommandSourceStack source) {
        return (net.minecraft.commands.CommandSourceStack) (Object) source;
    }

    @Override
    public ArgumentType<EntitySelectorArgumentResolver> entity() {
        return new NativeWrapperArgumentType<>(EntityArgument.entity(),
                result -> source -> List.of(bukkit(result.findSingleEntity(nms(source)))));
    }

    @Override
    public ArgumentType<EntitySelectorArgumentResolver> entities() {
        return new NativeWrapperArgumentType<>(EntityArgument.entities(),
                result -> source -> result.findEntities(nms(source)).stream().map(CardboardVanillaArgumentProvider::bukkit).toList());
    }

    @Override
    public ArgumentType<PlayerSelectorArgumentResolver> player() {
        return new NativeWrapperArgumentType<>(EntityArgument.player(),
                result -> source -> List.of((Player) bukkit(result.findSinglePlayer(nms(source)))));
    }

    @Override
    public ArgumentType<PlayerSelectorArgumentResolver> players() {
        return new NativeWrapperArgumentType<>(EntityArgument.players(),
                result -> source -> result.findPlayers(nms(source)).stream().map(p -> (Player) bukkit(p)).toList());
    }

    @Override
    public ArgumentType<PlayerProfileListResolver> playerProfiles() {
        throw unsupported("playerProfiles");
    }

    @Override
    public ArgumentType<BlockPositionResolver> blockPosition() {
        throw unsupported("blockPosition");
    }

    @Override
    public ArgumentType<ColumnBlockPositionResolver> columnBlockPosition() {
        throw unsupported("columnBlockPosition");
    }

    @Override
    public ArgumentType<FinePositionResolver> finePosition(boolean centerIntegers) {
        throw unsupported("finePosition");
    }

    @Override
    public ArgumentType<ColumnFinePositionResolver> columnFinePosition(boolean centerIntegers) {
        throw unsupported("columnFinePosition");
    }

    @Override
    public ArgumentType<RotationResolver> rotation() {
        throw unsupported("rotation");
    }

    @Override
    public ArgumentType<AngleResolver> angle() {
        throw unsupported("angle");
    }

    @Override
    public ArgumentType<AxisSet> axes() {
        throw unsupported("axes");
    }

    @Override
    public ArgumentType<BlockState> blockState() {
        throw unsupported("blockState");
    }

    @Override
    public ArgumentType<BlockInWorldPredicate> blockInWorldPredicate() {
        throw unsupported("blockInWorldPredicate");
    }

    @Override
    public ArgumentType<ItemStack> itemStack() {
        throw unsupported("itemStack");
    }

    @Override
    public ArgumentType<ItemStackPredicate> itemStackPredicate() {
        throw unsupported("itemStackPredicate");
    }

    @Override
    public ArgumentType<NamedTextColor> namedColor() {
        throw unsupported("namedColor");
    }

    @Override
    public ArgumentType<TextColor> hexColor() {
        throw unsupported("hexColor");
    }

    @Override
    public ArgumentType<Component> component() {
        throw unsupported("component");
    }

    @Override
    public ArgumentType<Style> style() {
        throw unsupported("style");
    }

    @Override
    public ArgumentType<SignedMessageResolver> signedMessage() {
        throw unsupported("signedMessage");
    }

    @Override
    public ArgumentType<DisplaySlot> scoreboardDisplaySlot() {
        throw unsupported("scoreboardDisplaySlot");
    }

    @Override
    public ArgumentType<NamespacedKey> namespacedKey() {
        throw unsupported("namespacedKey");
    }

    @Override
    public ArgumentType<Key> key() {
        throw unsupported("key");
    }

    @Override
    public ArgumentType<IntegerRangeProvider> integerRange() {
        throw unsupported("integerRange");
    }

    @Override
    public ArgumentType<DoubleRangeProvider> doubleRange() {
        throw unsupported("doubleRange");
    }

    @Override
    public ArgumentType<World> world() {
        throw unsupported("world");
    }

    @Override
    public ArgumentType<GameMode> gameMode() {
        throw unsupported("gameMode");
    }

    @Override
    public ArgumentType<HeightMap> heightMap() {
        throw unsupported("heightMap");
    }

    @Override
    public ArgumentType<UUID> uuid() {
        throw unsupported("uuid");
    }

    @Override
    public ArgumentType<Criteria> objectiveCriteria() {
        throw unsupported("objectiveCriteria");
    }

    @Override
    public ArgumentType<LookAnchor> entityAnchor() {
        throw unsupported("entityAnchor");
    }

    @Override
    public ArgumentType<Integer> time(int minTicks) {
        throw unsupported("time");
    }

    @Override
    public ArgumentType<Mirror> templateMirror() {
        throw unsupported("templateMirror");
    }

    @Override
    public ArgumentType<StructureRotation> templateRotation() {
        throw unsupported("templateRotation");
    }

    @Override
    public <T> ArgumentType<TypedKey<T>> resourceKey(RegistryKey<T> registryKey) {
        throw unsupported("resourceKey");
    }

    @Override
    public <T> ArgumentType<T> resource(RegistryKey<T> registryKey) {
        throw unsupported("resource");
    }

    @FunctionalInterface
    interface ResultConverter<T, R> {
        R convert(T type) throws CommandSyntaxException;
    }

    /** An API-facing argument type that wraps a vanilla one and converts its parse result. */
    public static final class NativeWrapperArgumentType<M, P> implements ArgumentType<P> {

        private final ArgumentType<M> nmsBase;
        private final ResultConverter<M, P> converter;

        NativeWrapperArgumentType(ArgumentType<M> nmsBase, ResultConverter<M, P> converter) {
            this.nmsBase = nmsBase;
            this.converter = converter;
        }

        public ArgumentType<M> nativeNmsArgumentType() {
            return this.nmsBase;
        }

        @Override
        public P parse(StringReader reader) throws CommandSyntaxException {
            return this.converter.convert(this.nmsBase.parse(reader));
        }

        @Override
        public <S> P parse(StringReader reader, S source) throws CommandSyntaxException {
            return this.converter.convert(this.nmsBase.parse(reader, source));
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            return this.nmsBase.listSuggestions(context, builder);
        }

        @Override
        public Collection<String> getExamples() {
            return this.nmsBase.getExamples();
        }
    }
}
