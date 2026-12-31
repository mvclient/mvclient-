package box.client.mixin;

import box.client.BoxClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class SwingMixin {
    @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
    private void mvclient$swing(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ClientPlayerEntity && BoxClient.swingTicks > 0) {
            cir.setReturnValue(BoxClient.swingTicks);
        }
    }
}
