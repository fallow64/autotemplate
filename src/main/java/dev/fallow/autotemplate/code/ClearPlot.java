package dev.fallow.autotemplate.code;

import dev.dfonline.flint.Flint;
import dev.dfonline.flint.hypercube.Mode;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;

import java.util.List;

/**
 * Handles automated clearing of a DiamondFire plot.
 * Intercepts container packets to automatically click through the clear dialog.
 */
public class ClearPlot {
    private static ClearPlot active = null;
    private static boolean initialized = false;

    private Step currentStep = Step.IDLE;
    private Runnable callback;

    private enum Step {
        IDLE, WAIT_FOR_OPTIONS, WAIT_FOR_CLEAR, DONE
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            // Clean up on disconnect
            active = null;
        });
    }

    public static boolean isRunning() {
        return active != null && active.currentStep != Step.IDLE && active.currentStep != Step.DONE;
    }

    public static void start(Runnable callback) {
        init();
        if (active != null && isRunning()) {
            throw new IllegalStateException("ClearPlot already running");
        }

        active = new ClearPlot();
        active.callback = callback;
        active.currentStep = Step.WAIT_FOR_OPTIONS;

        // check precondition that player is in dev mode
        if (Flint.getUser().getMode() != Mode.DEV) {
            throw new IllegalStateException("Player must be within dev mode.");
        }

        // send command (the next action is handled by inventory update)
        MinecraftClient client = Flint.getClient();
        if (client.player != null && client.player.networkHandler != null) {
            client.player.networkHandler.sendChatCommand("plot clear");
        }
    }

    public static boolean onContainerUpdate(int containerId, int stateId, List<ItemStack> items) {
        if (active == null || active.currentStep == Step.IDLE || active.currentStep == Step.DONE) {
            return false;
        }

        MinecraftClient client = Flint.getClient();
        if (client.player == null) return false;

        if (active.currentStep == Step.WAIT_FOR_OPTIONS) {
            // Click on the options to set them (slots 9, 14, 15, 44)
            for (int slot : List.of(9, 14, 15, 44)) {
                if (slot < items.size()) {
                    Int2ObjectMap<ItemStackHash> modified = Int2ObjectMaps.singleton(slot, ItemStackHash.EMPTY);
                    client.player.networkHandler.sendPacket(new ClickSlotC2SPacket(containerId, stateId, (short) slot, (byte) 0, SlotActionType.PICKUP, modified, ItemStackHash.EMPTY));
                }
            }
            active.currentStep = Step.WAIT_FOR_CLEAR;
            return true;
        }

        if (active.currentStep == Step.WAIT_FOR_CLEAR) {
            int slot = 11;
            if (slot < items.size()) {
                ItemStack itemStack = items.get(slot);
                if (itemStack.getItem().equals(Items.GREEN_CONCRETE)) {
                    Int2ObjectMap<ItemStackHash> modified = Int2ObjectMaps.singleton(slot, ItemStackHash.EMPTY);
                    client.player.networkHandler.sendPacket(new ClickSlotC2SPacket(containerId, stateId, (short) slot, (byte) 0, SlotActionType.PICKUP, modified, ItemStackHash.EMPTY));
                    active.currentStep = Step.DONE;
                    if (active.callback != null) {
                        active.callback.run();
                    }
                    active = null;
                    return true;
                }
            }
        }

        return false;
    }

    /** Returns true if the packet should be cancelled. */
    public static boolean handlePacket(Packet<?> packet) {
        if (active == null || active.currentStep == Step.IDLE || active.currentStep == Step.DONE) {
            // if ClearPlot is not active
            return false;
        } else if (packet instanceof InventoryS2CPacket inventoryPacket) {
            // if it's an inventory packet (and active)
            return ClearPlot.onContainerUpdate(
                    inventoryPacket.syncId(),
                    inventoryPacket.revision(),
                    inventoryPacket.contents()
            );
        } else {
            // it's not an inventory event so just continue on UNLESS its side effects from clearing
            return packet instanceof PlaySoundFromEntityS2CPacket || packet instanceof OpenScreenS2CPacket || packet instanceof ScreenHandlerSlotUpdateS2CPacket;
        }
    }
}
