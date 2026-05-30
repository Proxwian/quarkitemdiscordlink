package com.example.quarkitemdiscordlink;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(QuarkItemDiscordLink.MOD_ID)
public class QuarkItemDiscordLink {
    public static final String MOD_ID = "quarkitemdiscordlink";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public QuarkItemDiscordLink() {
        MinecraftForge.EVENT_BUS.register(ChatItemRelay.class);
        LOGGER.info("Quark Item Discord Link loaded");
    }
}
