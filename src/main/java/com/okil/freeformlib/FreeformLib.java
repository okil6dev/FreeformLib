package com.okil.freeformlib;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

//? if fabric {
/*import net.fabricmc.api.ClientModInitializer;

public final class FreeformLib implements ClientModInitializer {
    public static final String MODID = "freeformlib";
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        LOGGER.info("FreeformLib loaded: free rotation angles (-180 to 180) and multi-axis rotation are enabled");
    }
}
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = FreeformLib.MODID, dist = Dist.CLIENT)
public final class FreeformLib {
    public static final String MODID = "freeformlib";
    private static final Logger LOGGER = LogUtils.getLogger();

    public FreeformLib() {
        LOGGER.info("FreeformLib loaded: free rotation angles (-180 to 180) and multi-axis rotation are enabled");
    }
}
//?}
