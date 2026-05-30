package com.example.quarkitemdiscordlink;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class QuarkShareRelay {
    private QuarkShareRelay() {
    }

    public static void relaySharedItem(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return;
        }

        String discordMessage = DiscordItemFormatter.format(player, stack.copy(), "");
        QuarkItemDiscordLink.LOGGER.info("Relaying Quark shared item to Discord: {} shared {}", player.getGameProfile().getName(), stack.getHoverName().getString());
        SdlinkBridge.sendChatMessage(player, discordMessage);
    }
}
