package com.mumu17.ctab_util.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Collections;
import java.util.stream.Stream;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {

    @Shadow
    public abstract ResourceManager getResourceManager();

    @ModifyArg(method = "createSearchTrees", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/searchtree/SearchRegistry;register(Lnet/minecraft/client/searchtree/SearchRegistry$Key;Lnet/minecraft/client/searchtree/SearchRegistry$TreeBuilderSupplier;)V", ordinal = 0), index = 1)
    private SearchRegistry.TreeBuilderSupplier<ItemStack> createSearchTrees(SearchRegistry.TreeBuilderSupplier<ItemStack> factory) {
        Language enLang = ClientLanguage.loadFrom(getResourceManager(), Collections.singletonList("en_us"), false);
        return ((items) -> new FullTextSearchTree<>(
                (stack) -> {
                    Stream<String> tooltipStream =
                            stack.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.Default.NORMAL.asCreative())
                                    .stream()
                                    .map(c -> ChatFormatting.stripFormatting(c.getString()).trim())
                                    .filter(s -> !s.isEmpty());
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
                (stack) -> Stream.of(
                        BuiltInRegistries.ITEM.getKey(stack.getItem())
                ), items)
        );
    }
}