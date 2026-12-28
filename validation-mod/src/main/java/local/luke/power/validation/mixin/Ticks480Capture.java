package local.luke.power.validation.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.Random;
import local.luke.power.validation.Ticks480Checks;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public class Ticks480Capture {
  @WrapOperation(method = "method_248", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;method_1602(Lnet/minecraft/world/World;IIILjava/util/Random;)V"))
  private void power$capture(Block block, World world, int x, int y, int z, Random random, Operation<Void> original) {
    var captured = Ticks480Checks.captured;
    if (captured == null) original.call(block, world, x, y, z, random);
    else captured.add((long)block.id << 52 | (x & 0x3ffffffL) << 26 | (z & 0x7ffffL) << 7 | y);
  }
}
