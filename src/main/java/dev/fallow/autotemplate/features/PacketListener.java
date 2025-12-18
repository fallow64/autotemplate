package dev.fallow.autotemplate.features;

import dev.dfonline.flint.feature.trait.PacketListeningFeature;
import dev.dfonline.flint.util.result.EventResult;
import dev.fallow.autotemplate.code.ClearPlot;
import net.minecraft.network.packet.Packet;

public class PacketListener implements PacketListeningFeature {
    @Override
    public EventResult onReceivePacket(Packet<?> packet) {
        // packet interceptor
        if (ClearPlot.handlePacket(packet)) return EventResult.CANCEL;
        return EventResult.PASS;
    }
}
