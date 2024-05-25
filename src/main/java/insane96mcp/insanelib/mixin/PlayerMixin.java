package insane96mcp.insanelib.mixin;

import insane96mcp.insanelib.event.ILEventFactory;
import insane96mcp.insanelib.module.base.FixFeature;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(at = @At(value = "RETURN", ordinal = 1), method = "getFlyingSpeed", cancellable = true)
    private void changeFlyingSpeed(CallbackInfoReturnable<Float> cir) {
        Optional<Float> flyingSpeed = FixFeature.getFlyingSpeed((Player) (Object) this);
        flyingSpeed.ifPresent(cir::setReturnValue);
    }

    @ModifyVariable(method = "causeFoodExhaustion", argsOnly = true, at = @At("HEAD"))
    private float changeExhaustionAmount(float amount) {
        return ILEventFactory.onPlayerExhaustionEvent((Player) (Object) this, amount);
    }
}
