package isensehostility.enchantment_enhancements.handler;

import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Game times remembered per entity, for short cooldowns. Kept in memory on the server only and
 * never saved: they last a few seconds, so losing them on a restart does not matter. Entities that
 * are removed are forgotten on their own.
 */
final class EntityTimers {
    private final Map<Entity, Long> times = new WeakHashMap<>();

    /** Whether no entity has a time, so callers can skip work on every tick. */
    boolean isEmpty() {
        return times.isEmpty();
    }

    /** The time stored for the entity, or {@code fallback} if there is none. */
    long get(Entity entity, long fallback) {
        Long time = times.get(entity);
        return time == null ? fallback : time;
    }

    void set(Entity entity, long time) {
        times.put(entity, time);
    }

    void remove(Entity entity) {
        times.remove(entity);
    }

    /** Whether a time was stored for the entity less than {@code ticks} ticks before {@code now}. */
    boolean isWithin(Entity entity, long now, long ticks) {
        Long time = times.get(entity);
        return time != null && now >= time && now - time < ticks;
    }
}
