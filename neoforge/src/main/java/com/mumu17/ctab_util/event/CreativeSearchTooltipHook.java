package com.mumu17.ctab_util.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Collections;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class CreativeSearchTooltipHook {

    private static Language EN_LANG;

    private static Language enLang() {
        if (EN_LANG == null) {
            EN_LANG = ClientLanguage.loadFrom(
                    Minecraft.getInstance().getResourceManager(),
                    Collections.singletonList("en_us"),
                    false
            );
        }
        return EN_LANG;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Component name = event.getItemStack().getHoverName();
        if (name.getContents() instanceof TranslatableContents tc) {
            String en = enLang().getOrDefault(tc.getKey(), tc.getKey());
            if (event.getToolTip().stream().anyMatch(c -> c.getString().startsWith(en))) return;
            event.getToolTip().add(
                    Component.literal(en).withColor(CommonColors.GRAY)
            );
        }
    }
}