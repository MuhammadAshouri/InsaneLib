package insane96mcp.insanelib.mixin;

import insane96mcp.insanelib.event.ILEventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Unique private Level insaneLib$level;
    @Unique private ItemStack insaneLib$itemStack;

    @Inject(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEatEffect(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void onEat(Level pLevel, ItemStack pFood, CallbackInfoReturnable<ItemStack> cir) {
        insaneLib$level = pLevel;
        insaneLib$itemStack = pFood;
    }

    @Inject(method = "addEatEffect", at = @At("HEAD"), cancellable = true)
    private void onAddEatEffect(FoodProperties foodProperties, CallbackInfo ci) {
        if (ILEventFactory.onAddEatEffect(insaneLib$itemStack, insaneLib$level, (LivingEntity) (Object) this))
            ci.cancel();
    }
}
