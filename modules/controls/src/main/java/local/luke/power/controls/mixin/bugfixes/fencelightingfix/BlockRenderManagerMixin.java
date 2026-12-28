package local.luke.power.controls.mixin.bugfixes.fencelightingfix;

import com.llamalad7.mixinextras.sugar.Local;
import local.luke.power.controls.ControlFeatures;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.client.render.block.BlockRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(BlockRenderManager.class)
public class BlockRenderManagerMixin {
    private static final String LUMINANCE = "Lnet/minecraft/block/Block;getLuminance(Lnet/minecraft/world/BlockView;III)F";

    /** The four edge samples below a fence post belong to the fence's own height. */
    @ModifyArg(method = "renderSmooth", index = 2, at = @At(value = "INVOKE", target = LUMINANCE),
            slice = @Slice(from = @At(value = "INVOKE", target = LUMINANCE, ordinal = 7),
                    to = @At(value = "INVOKE", target = LUMINANCE, ordinal = 10)))
    private int fenceLightHeight(int y, @Local(argsOnly = true) Block block) {
        return block instanceof FenceBlock && ControlFeatures.BUGFIXES_CONFIG.fenceLightingFix ? y + 1 : y;
    }
}
