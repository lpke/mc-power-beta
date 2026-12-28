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

    /**
     * Every constructor counts: entering or leaving another dimension creates its world with a different one. They are
     * listed because the refmap resolves a wildcard to only one of them.
     */
    @WrapOperation(
            method = {
                    "<init>(Lnet/minecraft/world/storage/WorldStorage;Ljava/lang/String;JLnet/minecraft/world/dimension/Dimension;)V",
                    "<init>(Lnet/minecraft/world/storage/WorldStorage;Ljava/lang/String;Lnet/minecraft/world/dimension/Dimension;J)V",
                    "<init>(Lnet/minecraft/world/World;Lnet/minecraft/world/dimension/Dimension;)V"
            },
            require = 3,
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
