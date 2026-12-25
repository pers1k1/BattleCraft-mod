package com.persiki84.battlecraft.mixin.superb;

import com.persiki84.battlecraft.parcool.ParkourFire;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

// SuperbWarfare 0.8.9 discards the return value of ShootEvent.Pre in GunItem.
@Mixin(targets = {
        "com.atsuishio.superbwarfare.network.message.send.ShootMessage",
        "com.atsuishio.superbwarfare.network.message.send.LaserShootMessage"
}, remap = false)
public abstract class ParkourShootMixin {
    @Inject(method = "handler(Ljava/util/function/Supplier;)V", at = @At("HEAD"), cancellable = true)
    private void battlecraft$checkHands(Supplier<NetworkEvent.Context> context, CallbackInfo callback) {
        if (ParkourFire.blocked(context.get().getSender())) callback.cancel();
    }
}
