package local.luke.power.mixin;

import net.modificationstation.stationapi.impl.world.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only access for bulk mesh reads. */
@Mixin(value = PalettedContainer.class, remap = false)
public interface PalettedContainerAccessor {
  @Accessor("data") PalettedContainer.Data<?> power$data();
}
