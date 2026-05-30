package com.example.quarkitemdiscordlink;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class DiscordItemFormatter {
    private DiscordItemFormatter() {
    }

    public static String format(ServerPlayer player, ItemStack stack, String rawMessage) {
        String playerName = player.getGameProfile().getName();
        String itemName = ChatFormatting.stripFormatting(stack.getHoverName().getString());
        String itemId = stack.getItem().builtInRegistryHolder().key().location().toString();
        int count = stack.getCount();

        StringBuilder message = new StringBuilder();
        message.append("**").append(escapeMarkdown(playerName)).append("** shared ");

        if (count > 1) {
            message.append(count).append("x ");
        }

        message.append("**").append(escapeMarkdown(itemName)).append("**");
        message.append(" `").append(itemId).append("`");

        if (rawMessage != null && !rawMessage.isBlank()) {
            message.append(" in chat: ").append(escapeMarkdown(rawMessage));
        }

        return message.toString();
    }

    private static String escapeMarkdown(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("_", "\\_")
                .replace("`", "\\`")
                .replace("~", "\\~")
                .replace("|", "\\|");
    }
}
