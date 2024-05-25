package insane96mcp.insanelib.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/**
 * Fired before eating effects are applied.
 * <p>
 * Canceling the event will not apply vanilla effects.
 */
public class AddEatEffectEvent extends LivingEvent implements ICancellableEvent {

    ItemStack stack;
    Level level;

    public AddEatEffectEvent(LivingEntity entity, ItemStack stack, Level level) {
        super(entity);
        this.stack = stack;
        this.level = level;
    }

    public ItemStack getStack() {
        return stack;
    }

    public Level getLevel() {
        return level;
    }
}
