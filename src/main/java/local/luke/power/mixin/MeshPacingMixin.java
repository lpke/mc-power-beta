package local.luke.power.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import local.luke.power.controls.util.ModOptions;
import local.luke.power.render.MeshPacing;
import net.minecraft.class_555;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** A zero deadline means an uncapped or captured frame, which keeps Beta's single rebuild step. */
@Mixin(class_555.class)
public class MeshPacingMixin {
  @Unique private static final int PACED = 1, NATIVE = 2;

  @WrapOperation(method = "method_1841", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/render/WorldRenderer;method_1549(Lnet/minecraft/entity/LivingEntity;Z)Z"))
  private boolean power$rebuild(WorldRenderer renderer, LivingEntity camera, boolean all, Operation<Boolean> original,
      @Local(argsOnly = true) long deadline, @Share("pacing") LocalIntRef pacing) {
    if (deadline != 0 && pacing.get() == 0)
      pacing.set(MeshPacing.FRAME.begin(System.nanoTime(), 1_000_000_000L / ModOptions.getFpsLimitValue()) ? PACED : NATIVE);
    boolean finished = original.call(renderer, camera, all);
    return finished | (pacing.get() == PACED && !MeshPacing.FRAME.another(System.nanoTime()));
  }

  /** Beta's own check compares this clock with its deadline, so a paced frame always sees time remaining. */
  @ModifyExpressionValue(method = "method_1841", at = @At(value = "INVOKE", target = "Ljava/lang/System;nanoTime()J", remap = false))
  private long power$clock(long now, @Local(argsOnly = true) long deadline, @Share("pacing") LocalIntRef pacing) {
    return pacing.get() == PACED ? deadline : now;
  }
}
