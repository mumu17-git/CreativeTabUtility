package com.mumu17.ctab_util.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Mixin(SessionSearchTrees.class)
public abstract class MixinSessionSearchTrees {

    @Invoker("getTooltipLines")
    abstract Stream<String> getTooltipLines(Stream<ItemStack> pItems, Item.TooltipContext pContext, TooltipFlag pTooltipFlag);

    @ModifyArg(method = "lambda$updateCreativeTooltips$15", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"), index = 0)
    private Supplier createSearchTrees(Supplier supplier, @Local(name = "item$tooltipcontext") Item.TooltipContext item$tooltipcontext, @Local(name = "tooltipflag") TooltipFlag tooltipflag, @Local(name = "pItems") List<ItemStack> pItems) {
        Language enLang = ClientLanguage.loadFrom(Minecraft.getInstance().getResourceManager(), Collections.singletonList("en_us"), false);
        return (() -> new FullTextSearchTree<>(
                (ItemStack stack) -> {
                    Stream<String> tooltipStream =
                            getTooltipLines(Stream.of(stack), item$tooltipcontext, tooltipflag);
                    Stream<String> enNameStream =
                            Stream.of(stack.getHoverName())
                                    .map(component -> {
                                        if (component.getContents() instanceof TranslatableContents tc) {
                                            return enLang.getOrDefault(tc.getKey(), tc.getKey());
                                        }
                                        return component.getString();
                                    })
                                    .map(s -> ChatFormatting.stripFormatting(s).trim())
                                    .filter(s -> !s.isEmpty());
                    return Stream.concat(enNameStream, tooltipStream);
                },
                (stack) -> stack.getItemHolder().unwrapKey().map(ResourceKey::location).stream(), pItems)
        );
    }
}