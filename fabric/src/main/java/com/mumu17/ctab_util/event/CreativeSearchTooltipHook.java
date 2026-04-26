package com.mumu17.ctab_util.event;


import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.CommonColors;

import java.util.Collections;

public class CreativeSearchTooltipHook {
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

    public static void init() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            Component hoverName = stack.getHoverName();
            if (hoverName.getContents() instanceof TranslatableContents tc) {
                String en = enLang().getOrDefault(tc.getKey(), tc.getKey());
                if (lines.stream().anyMatch(c -> c.getString().startsWith(en))) return;
                lines.add(
                        Component.literal(en).withColor(CommonColors.GRAY)
                );
            }
        });
    }
}