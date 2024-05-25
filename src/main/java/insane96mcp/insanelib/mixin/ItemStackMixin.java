package insane96mcp.insanelib.mixin;

import insane96mcp.insanelib.event.ILEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import javax.annotation.Nullable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
	@ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At(value = "STORE"), argsOnly = true)
	public int onHurtAmount(int amount, int pAmount, RandomSource randomSource, @Nullable LivingEntity livingEntity, Runnable onBreakCallback) {
		if (livingEntity == null)
			return amount;
		return ILEventFactory.getHurtAmount((ItemStack) (Object) this, amount, randomSource, livingEntity);
	}
}
