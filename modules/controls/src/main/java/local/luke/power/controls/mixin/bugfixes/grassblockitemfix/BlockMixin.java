package local.luke.power.controls.mixin.bugfixes.grassblockitemfix;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.luke.power.controls.ControlFeatures;
import net.minecraft.block.Block;
import net.minecraft.block.GrassBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Terrain asks for every visible face, so this must not allocate a callback.
@Mixin(Block.class)
public class BlockMixin {
    @ModifyReturnValue(method = "getTexture(II)I", at = @At("RETURN"))
    private int grassItemTexture(int texture, int side, int meta) {
        if (!((Object) this instanceof GrassBlock) || !ControlFeatures.BUGFIXES_CONFIG.grassBlockItemFix) return texture;
        return switch (side) {
            case 0 -> 2;
            case 1 -> 0;
            default -> 3;
        };
    }
}
