package box.client.mixin;

import box.client.BoxClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void mvclient$click(long window, int button, int action, int mods, CallbackInfo ci) {
        // action 1 = pressionou, button 0 = esquerdo
        if (action == 1 && button == 0 && MinecraftClient.getInstance().currentScreen == null) {
            BoxClient.CLICKS.add(System.currentTimeMillis());
        }
    }
}
