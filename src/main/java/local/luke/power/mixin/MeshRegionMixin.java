package local.luke.power.mixin;

import local.luke.power.render.MeshRegion;
import local.luke.power.render.WaterTerrain;
import net.minecraft.class_42;
import net.minecraft.class_66;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Gives the native section builder faster answers to the same questions. */
@Mixin(class_66.class)
public class MeshRegionMixin {
  @Redirect(method = "method_296", at = @At(value = "NEW", target = "net/minecraft/class_42"))
  private class_42 power$region(World world, int x, int y, int z, int maxX, int maxY, int maxZ) {
    return WaterTerrain.region(world, x, y, z, maxX, maxY, maxZ);
  }

  @Redirect(method = "method_296", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/BlockView;getBlockId(III)I"))
  private int power$drawnBlock(BlockView region, int x, int y, int z) {
    return region instanceof MeshRegion mesh ? mesh.drawnBlock(x, y, z) : region.getBlockId(x, y, z);
  }
}
