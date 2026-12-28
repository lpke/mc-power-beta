package local.luke.power.controls.mixin.tweaks.autosaveinterval;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import static local.luke.power.controls.ControlFeatures.GENERAL_CONFIG;

@Mixin(World.class)
public class WorldMixin {

    @Shadow
    protected int saveInterval;

    /** Every constructor counts: entering or leaving another dimension creates its world with a different one. */
    @WrapOperation(
            method = "<init>*",
            at = @At(
                    value = "FIELD",
                    opcode = Opcodes.PUTFIELD,
                    target = "Lnet/minecraft/world/World;saveInterval:I"
            )
    )
    private void power$interval(World instance, int value, Operation<Void> original) {
        original.call(instance, GENERAL_CONFIG.autosaveInterval * 20);
    }
}
