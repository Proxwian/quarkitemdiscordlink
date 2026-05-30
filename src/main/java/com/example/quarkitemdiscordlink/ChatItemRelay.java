package com.example.quarkitemdiscordlink;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Optional;

public final class ChatItemRelay {
    private ChatItemRelay() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onServerChat(ServerChatEvent event) {
        Component chatMessage = event.getMessage();
        Optional<ItemStack> sharedStack = QuarkItemDetector.findSharedItem(chatMessage);

        if (sharedStack.isEmpty()) {
            return;
        }

        ServerPlayer player = event.getPlayer();
        String discordMessage = DiscordItemFormatter.format(player, sharedStack.get(), event.getRawText());
        SdlinkBridge.sendChatMessage(player, discordMessage);
    }
}
