package gg.moonflower.etched.client;

import gg.moonflower.etched.common.item.BoomboxItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Ticks boomboxes held by entities.
 *
 * <p>NeoForge called {@code Item#onLivingEntityUpdateClient} from {@code LivingEntity#tick}; Fabric has
 * no such hook, so the client tick drives {@link BoomboxItem#onLivingEntityUpdateClient} itself. The
 * player's own inventory (including other players' held items) is scanned every tick, and nearby
 * living entities are checked so boomboxes held by other mobs/players also start playing.</p>
 */
public final class BoomboxTracker {

    private static final double RANGE = 48.0;

    private BoomboxTracker() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null) {
                return;
            }

            BoomboxItem.onLivingEntityUpdateClient(client.player);
            for (Entity entity : client.level.getEntities(client.player, client.player.getBoundingBox().inflate(RANGE))) {
                if (entity != client.player && entity instanceof LivingEntity living) {
                    BoomboxItem.onLivingEntityUpdateClient(living);
                }
            }
        });
    }
}
