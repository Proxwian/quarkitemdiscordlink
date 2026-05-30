package com.example.quarkitemdiscordlink;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class QuarkItemDetector {
    private QuarkItemDetector() {
    }

    public static Optional<ItemStack> findSharedItem(Component component) {
        if (component == null) {
            return Optional.empty();
        }

        Optional<ItemStack> fromStyle = findItemInStyle(component);
        if (fromStyle.isPresent()) {
            return fromStyle;
        }

        if (component.getContents() instanceof TranslatableContents translatable) {
            for (Object arg : translatable.getArgs()) {
                if (arg instanceof Component child) {
                    Optional<ItemStack> fromArg = findSharedItem(child);
                    if (fromArg.isPresent()) {
                        return fromArg;
                    }
                }
            }
        }

        for (Component sibling : component.getSiblings()) {
            Optional<ItemStack> fromSibling = findSharedItem(sibling);
            if (fromSibling.isPresent()) {
                return fromSibling;
            }
        }

        return Optional.empty();
    }

    private static Optional<ItemStack> findItemInStyle(Component component) {
        HoverEvent hoverEvent = component.getStyle().getHoverEvent();
        if (hoverEvent == null || hoverEvent.getAction() != HoverEvent.Action.SHOW_ITEM) {
            return Optional.empty();
        }

        HoverEvent.ItemStackInfo itemInfo = hoverEvent.getValue(HoverEvent.Action.SHOW_ITEM);
        if (itemInfo == null) {
            return Optional.empty();
        }

        ItemStack stack = itemInfo.getItemStack();
        return stack.isEmpty() ? Optional.empty() : Optional.of(stack.copy());
    }
}
