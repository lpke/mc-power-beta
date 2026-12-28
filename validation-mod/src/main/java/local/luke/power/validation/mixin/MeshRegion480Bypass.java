package local.luke.power.validation.mixin;

import local.luke.power.render.WaterTerrain;
import local.luke.power.validation.Mesh480Checks;
import net.minecraft.class_42;
import net.minecraft.class_43;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fixture-only control arm: the native render region with no cached terrain reads. */
@Mixin(value = WaterTerrain.class, remap = false)
public class MeshRegion480Bypass {
  @Inject(method = "region", at = @At("HEAD"), cancellable = true)
  private static void power$native(World world, int x, int y, int z, int maxX, int maxY, int maxZ, CallbackInfoReturnable<class_42> cir) {
    if (Mesh480Checks.bypass) cir.setReturnValue(new class_42(world, x, y, z, maxX, maxY, maxZ));
  }
  @Inject(method = "cacheable", at = @At("HEAD"), cancellable = true)
  private static void power$uncached(class_43 chunk, CallbackInfoReturnable<Boolean> cir) {
    if (Mesh480Checks.bypass) cir.setReturnValue(false);
  }
}
