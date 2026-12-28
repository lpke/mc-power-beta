package local.luke.power.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import local.luke.power.world.ChunkAhead;
import local.luke.power.world.NativeSections;
import net.minecraft.class_43;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spreads chunk loading ahead of movement, and passes over random ticks that cannot reach a ticking block. */
@Mixin(World.class)
public class WorldChunkTickMixin {
  @Shadow protected int field_203;
  @Unique private final ChunkAhead power$ahead = new ChunkAhead();

  @Inject(method = "method_248", at = @At("TAIL"))
  private void power$loadAhead(CallbackInfo ci) { power$ahead.tick((World)(Object)this); }

  /** The native loop still handles every position that could tick, with the same random sequence. */
  @ModifyExpressionValue(method = "method_248", at = @At(value = "CONSTANT", args = "intValue=80"))
  private int power$skipInert(int count, @Local class_43 chunk, @Local(index = 6) int index, @Share("skipped") LocalIntRef skipped) {
    if (!NativeSections.standard(chunk) || !NativeSections.standard((World)(Object)this)) return count;
    if (index == 0) skipped.set(0);
    int next = field_203, passed = skipped.get();
    while (index + passed < count && NativeSections.inert(chunk, next = NativeSections.nextTick(next))) { field_203 = next; passed++; }
    skipped.set(passed);
    return count - passed;
  }
}
