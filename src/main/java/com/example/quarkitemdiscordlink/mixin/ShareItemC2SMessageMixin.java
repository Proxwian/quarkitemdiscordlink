package com.example.quarkitemdiscordlink.mixin;

import com.example.quarkitemdiscordlink.QuarkShareRelay;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "org.violetmoon.quark.base.network.message.ShareItemC2SMessage", remap = false)
@Pseudo
public class ShareItemC2SMessageMixin {
    @Shadow
    public ItemStack toShare;

    @Inject(
            method = "lambda$receive$0(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/violetmoon/zeta/network/ZetaNetworkHandler;sendToAllPlayers(Lorg/violetmoon/zeta/network/IZetaMessage;Lnet/minecraft/server/MinecraftServer;)V"
            ),
            remap = false
    )
    private void quarkitemdiscordlink$relaySharedItem(ServerPlayer sender, CallbackInfo callbackInfo) {
        QuarkShareRelay.relaySharedItem(sender, toShare);
    }
}
