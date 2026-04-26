package com.mumu17.ctab_util;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class CreativeTabUtility {

    public CreativeTabUtility(IEventBus eventBus) {
        CommonClass.init();
    }
}