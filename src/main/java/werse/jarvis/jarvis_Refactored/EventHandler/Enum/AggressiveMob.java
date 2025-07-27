package werse.jarvis.jarvis_Refactored.EventHandler.Enum;

import org.bukkit.entity.EntityType;
import java.util.EnumSet;

public enum AggressiveMob {
    ZOMBIE,
    ZOMBIE_VILLAGER,
    SKELETON,
    CREEPER,
    SPIDER,
    ENDERMAN,
    WITCH,
    DROWNED,
    STRAY,
    HUSK,
    PHANTOM,
    SLIME,
    BLAZE,
    PILLAGER,
    VINDICATOR,
    GUARDIAN,
    EVOKER;

    private static final EnumSet<EntityType> TYPES = EnumSet.noneOf(EntityType.class);

    static {
        for (AggressiveMob mob : values()) {
            TYPES.add(EntityType.valueOf(mob.name()));
        }
    }

    public static boolean isAggressive(EntityType type) {
        return TYPES.contains(type);
    }
}
