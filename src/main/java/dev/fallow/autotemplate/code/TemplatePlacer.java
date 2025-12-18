package dev.fallow.autotemplate.code;

import dev.dfonline.flint.Flint;
import dev.dfonline.flint.util.message.impl.prefix.ErrorMessage;
import dev.dfonline.flint.util.message.impl.prefix.InfoMessage;
import dev.fallow.autotemplate.util.MovementUtil;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

import java.util.List;

/**
 * Handles automated placement of code templates in a DiamondFire dev plot.
 * Templates are placed in a grid layout starting from the plot's dev origin.
 */
public class TemplatePlacer {
    private static final int TEMPLATES_PER_ROW = 6;
    private static final int X_SPACING = 3;
    private static final int Y_SPACING = 5;

    private final Vec3i devOrigin;
    private final List<ItemStack> templates;
    private final TemplatePlacerConfig config;

    private int currentIndex = 0;
    private int ticksUntilNext = 0;
    private PlaceState state = PlaceState.IDLE;
    private Vec3d targetPos = null;

    private enum PlaceState {
        IDLE,
        TELEPORTING_UP,
        TELEPORTING_HORIZONTAL,
        GIVING_ITEM,
        PLACING,
        WAITING
    }

    /**
     * Static manager for running a single TemplatePlacer instance.
     * Registers tick events and manages the active placement session.
     */
    public static class Runner {
        private static TemplatePlacer active = null;
        private static boolean initialized = false;

        public static void init() {
            if (initialized) return;
            initialized = true;
            ClientTickEvents.END_CLIENT_TICK.register(Runner::onTick);
        }

        public static void start(TemplatePlacer placer) {
            active = placer;
            active.state = PlaceState.TELEPORTING_UP;
        }

        public static void abort() {
            if (active != null) {
                Flint.getUser().sendMessage(new InfoMessage("Aborted after placing " + active.currentIndex + " templates."));
                active = null;
            }
        }

        public static boolean isRunning() {
            return active != null;
        }

        public static TemplatePlacer getActive() {
            return active;
        }

        private static void onTick(MinecraftClient client) {
            if (active == null) return;
            active.tick(client);
        }
    }

    public TemplatePlacer(Vec3i devOrigin, List<ItemStack> templates) {
        this(devOrigin, templates, TemplatePlacerConfig.DEFAULT);
    }

    public TemplatePlacer(Vec3i devOrigin, List<ItemStack> templates, TemplatePlacerConfig config) {
        this.devOrigin = devOrigin;
        this.templates = templates;
        this.config = config;
        Flint.getUser().sendMessage(new InfoMessage("Templates to place: " + templates.size()));
    }

    /**
     * Calculate position for template at given index.
     * Layout: 6 templates per row, 3-block x-spacing, 4-block y-spacing between rows.
     * First template at (-1, 1, 1) offset from devOrigin.
     */
    private Vec3i getTemplatePosition(int index) {
        int row = index / TEMPLATES_PER_ROW;
        int col = index % TEMPLATES_PER_ROW;

        int x = devOrigin.getX() - 1 - (col * X_SPACING);
        int y = devOrigin.getY() + 1 + (row * Y_SPACING);
        int z = devOrigin.getZ() + 1;

        return new Vec3i(x, y, z);
    }

    public void run() {
        if (Runner.isRunning()) {
            Flint.getUser().sendMessage(new ErrorMessage("A template placement session is already in progress. Use `/autotemplate abort` to cancel it."));
            return;
        }

        if (templates.isEmpty()) {
            Flint.getUser().sendMessage(new InfoMessage("No templates to place."));
            return;
        }

        Runner.init();
        Runner.start(this);
    }

    private void tick(MinecraftClient client) {
        if (currentIndex >= templates.size()) {
            // done!
            Flint.getUser().sendMessage(new InfoMessage("Finished placing " + templates.size() + " templates!"));
            Runner.active = null;
            return;
        }

        if (ticksUntilNext > 0) {
            ticksUntilNext--;
            return;
        }

        ClientPlayerEntity player = client.player;
        if (player == null) {
            Runner.active = null;
            return;
        }

        switch (state) {
            case TELEPORTING_UP -> {
                MovementUtil.ensureFlying(player);

                if (targetPos == null) {
                    Vec3i pos = getTemplatePosition(currentIndex);
                    targetPos = new Vec3d(pos.getX() - 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                }

                Vec3d currentPos = player.getPos();
                double verticalDistance = targetPos.y - currentPos.y;

                if (verticalDistance <= 0.1) {
                    state = PlaceState.TELEPORTING_HORIZONTAL;
                } else {
                    Vec3d verticalTarget = new Vec3d(currentPos.x, targetPos.y, currentPos.z);
                    Vec3d newPos = MovementUtil.moveToward(currentPos, verticalTarget, config.maxMoveDistance());
                    MovementUtil.teleportTo(player, newPos);
                }
                ticksUntilNext = config.moveStepDelay();
            }
            case TELEPORTING_HORIZONTAL -> {
                Vec3d currentPos = player.getPos();
                Vec3d horizontalTarget = new Vec3d(targetPos.x, currentPos.y, targetPos.z);
                double distance = MovementUtil.horizontalDistance(currentPos, horizontalTarget);

                if (distance <= 0.1) {
                    targetPos = null;
                    state = PlaceState.GIVING_ITEM;
                    ticksUntilNext = config.afterArriveDelay();
                } else {
                    Vec3d newPos = MovementUtil.moveToward(currentPos, horizontalTarget, config.maxMoveDistance());
                    MovementUtil.teleportTo(player, newPos);
                    ticksUntilNext = config.moveStepDelay();
                }
            }
            case GIVING_ITEM -> {
                ItemStack item = templates.get(currentIndex);

                int slot = player.getInventory().getSelectedSlot();
                player.getInventory().setStack(slot, item);

                ClientPlayNetworkHandler connection = player.networkHandler;
                connection.sendPacket(new CreativeInventoryActionC2SPacket(
                        36 + slot,
                        item
                ));

                state = PlaceState.PLACING;
                ticksUntilNext = config.afterGiveItemDelay();
            }
            case PLACING -> {
                Vec3i pos = getTemplatePosition(currentIndex);
                BlockPos blockPos = new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ());

                BlockHitResult hitResult = new BlockHitResult(
                        Vec3d.ofCenter(blockPos),
                        Direction.UP,
                        blockPos,
                        false
                );

                client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hitResult);

                state = PlaceState.WAITING;
                ticksUntilNext = config.afterPlaceDelay();
            }
            case WAITING -> {
                currentIndex++;
                state = PlaceState.TELEPORTING_UP;
            }
            default -> {
            }
        }
    }
}
