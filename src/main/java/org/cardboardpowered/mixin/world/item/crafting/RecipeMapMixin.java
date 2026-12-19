package org.cardboardpowered.mixin.world.item.crafting;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.*;
import org.cardboardpowered.bridge.world.item.crafting.RecipeMapBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.Map;

@Mixin(value = RecipeMap.class, priority = 500)
public abstract class RecipeMapMixin implements RecipeMapBridge {
    @Shadow
    @Final
    public Multimap<RecipeType<?>, RecipeHolder<?>> byType;

    @Shadow
    @Final
    public Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey;

    @Shadow
    public abstract <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> recipeType);

    // CraftBukkit start - mutable
    // Do not cancel "create" at HEAD: that would skip other mods' injectors into it (Fabric API's recipe
    // sync fills its per-serializer map there, and its absence crashes every player join).
    // Instead let the original run and swap its immutable result for mutable copies at RETURN.
    // Priority is lower than the default, so this runs before such mods attach data to the returned object.
    @ModifyReturnValue(method = "create", at = @At("RETURN"))
    private static RecipeMap createCraftBukkit(RecipeMap original) {
        RecipeMapMixin o = (RecipeMapMixin) (Object) original;
        return new RecipeMap(com.google.common.collect.LinkedHashMultimap.create(o.byType), com.google.common.collect.Maps.newLinkedHashMap(o.byKey));
    }

    @Override
    public void cardboard$addRecipe(RecipeHolder<?> holder) {
        Collection<RecipeHolder<?>> recipes = this.byType.get(holder.value().getType());

        if (this.byKey.containsKey(holder.id())) {
            throw new IllegalStateException("Duplicate recipe ignored with ID " + holder.id());
        } else {
            recipes.add(holder);
            this.byKey.put(holder.id(), holder);
        }
    }
    // CraftBukkit end

    // Paper start - replace removeRecipe implementation
    @Override
    public <T extends RecipeInput> boolean cardboard$removeRecipe(ResourceKey<Recipe<T>> mcKey) {
        //noinspection unchecked
        final RecipeHolder<Recipe<T>> remove = (RecipeHolder<Recipe<T>>) this.byKey.remove(mcKey);
        if (remove == null) {
            return false;
        }
        final Collection<? extends RecipeHolder<? extends Recipe<T>>> recipes = this.byType(remove.value().getType());
        return recipes.remove(remove);
        // Paper end - why are you using a loop???
    }
    // Paper end - replace removeRecipe implementation
}
