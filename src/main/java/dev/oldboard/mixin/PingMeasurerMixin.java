package dev.oldboard.mixin;

import dev.oldboard.PingTracker;
import net.minecraft.client.network.PingMeasurer;
import net.minecraft.network.packet.s2c.query.PingResultS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PingMeasurer.class)
public abstract class PingMeasurerMixin {
    @Inject(method = "onPingResult", at = @At("HEAD"))
    private void donutoldboard$recordPing(PingResultS2CPacket packet, CallbackInfo ci) {
        PingTracker.onPingResult(packet.startTime());
    }
}
