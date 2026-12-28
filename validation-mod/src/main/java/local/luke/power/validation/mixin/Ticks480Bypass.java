package local.luke.power.validation.mixin;

import local.luke.power.validation.Ticks480Checks;
import local.luke.power.world.NativeSections;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fixture-only control arm: every random tick position is visited natively. */
@Mixin(value = NativeSections.class, remap = false)
public class Ticks480Bypass {
  @Inject(method = "standard(Lnet/minecraft/world/World;)Z", at = @At("HEAD"), cancellable = true, remap = true)
  private static void power$native(World world, CallbackInfoReturnable<Boolean> cir) { if (Ticks480Checks.bypass) cir.setReturnValue(false); }
}
