package com.mumu17.ctab_util;

import com.mumu17.ctab_util.event.CreativeSearchTooltipHook;
import net.fabricmc.api.ClientModInitializer;

public class ClientCreativeTabUtility implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CreativeSearchTooltipHook.init();
    }
}

