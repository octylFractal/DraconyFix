/*
 * SPDX-FileCopyrightText: Octavia Togami <octy@octyl.net>
 * SPDX-License-Identifier: MPL-2.0
 */

package dev.dracony.minecraft.fix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Improves the performance of {@code RecipeManager#getRecipeFor} by not using streams.
 */
@Mixin(RecipeManager.class)
abstract class RecipeManagerGetRecipeFor {
    @Unique
    private static final String GET_RECIPE_FOR = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;";

    // There's no way to replace a range of instructions, so we have to individually replace each one.
    @WrapOperation(
        method = GET_RECIPE_FOR,
        at = @At(value = "INVOKE", target = "Ljava/util/Collection;stream()Ljava/util/stream/Stream;")
    )
    @Nullable
    private <T> java.util.stream.Stream<T> removeStream(
        Collection<T> instance,
        Operation<Stream<T>> original,
        @Share("originalCollection") LocalRef<Collection<T>> originalCollection
    ) {
        originalCollection.set(instance);
        // No one should get a stream, we'll just blow up if they try.
        return null;
    }

    @WrapOperation(
        method = GET_RECIPE_FOR,
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;"
        )
    )
    @Nullable
    private <T> java.util.stream.Stream<T> removeFilter(
        Stream<T> instance,
        Predicate<T> filter,
        Operation<Stream<T>> original
    ) {
        // Do nothing, we'll filter later.
        return null;
    }

    @WrapOperation(
        method = GET_RECIPE_FOR,
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/stream/Stream;findFirst()Ljava/util/Optional;"
        )
    )
    private <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> replaceFindFirst(
        Stream<RecipeHolder<T>> instance,
        Operation<Optional<RecipeHolder<T>>> original,
        @Share("originalCollection") LocalRef<Collection<RecipeHolder<T>>> originalCollection,
        @Local(argsOnly = true) I input,
        @Local(argsOnly = true) Level level
    ) {
        for (RecipeHolder<T> holder : originalCollection.get()) {
            T recipe = holder.value();
            if (recipe.matches(input, level)) {
                return Optional.of(holder);
            }
        }
        return Optional.empty();
    }
}
