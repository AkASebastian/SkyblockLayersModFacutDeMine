package com.example.skyblocklayers;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(SkyblockLayersMod.MOD_ID)
public class SkyblockLayersMod {
    public static final String MOD_ID = "skyblocklayers";

    public SkyblockLayersMod() {
        // Ne abonăm la tickurile de lume (după tick)
        TickEvent.LevelTickEvent.Post.BUS.addListener(WorldTickHandler::onWorldTick);
    }
}
