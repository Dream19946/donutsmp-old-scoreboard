package dev.oldboard;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.util.Util;

/**
 * Measures the real round trip to the server with the same ping packet the F3 ping chart uses.
 * The tab-list latency is only a fallback: servers behind a proxy (like DonutSMP) often report 0 there.
 */
public final class PingTracker {
    private static final int INTERVAL_TICKS = 40;

    private static volatile int lastPing = -1;
    private static int ticks = INTERVAL_TICKS;

    private PingTracker() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (handler == null) {
            lastPing = -1;
            ticks = INTERVAL_TICKS; // ping right away after joining
            return;
        }
        if (++ticks >= INTERVAL_TICKS && OldBoardClient.isActive(client)) {
            ticks = 0;
            handler.sendPacket(new QueryPingC2SPacket(Util.getMeasuringTimeMs()));
        }
    }

    /** Called for every ping answer from the server (ours and the F3 chart's). */
    public static void onPingResult(long startTime) {
        lastPing = (int) Math.max(0, Util.getMeasuringTimeMs() - startTime);
    }

    /** Current ping in ms, or -1 when unknown. */
    public static int getPing(MinecraftClient client) {
        if (lastPing >= 0) {
            return lastPing;
        }
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (handler != null && client.player != null) {
            PlayerListEntry entry = handler.getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                return entry.getLatency();
            }
        }
        return -1;
    }
}
