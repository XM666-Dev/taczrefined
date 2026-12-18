package com.xm666.taczrefined;

import com.mojang.logging.LogUtils;
import com.xm666.taczrefined.handler.ClientConfigHandler;
import com.xm666.taczrefined.network.ReloadCheckPayloads;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(TaCZRefined.MODID)
public class TaCZRefined {
    public static final String MODID = "taczrefined";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TaCZRefined(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(ReloadCheckPayloads::register);
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        if (!FMLEnvironment.dist.isClient()) return;

        ClientConfigHandler.register(modContainer);
    }
}
