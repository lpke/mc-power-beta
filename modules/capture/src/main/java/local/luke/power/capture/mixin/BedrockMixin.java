package local.luke.power.capture.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.luke.power.capture.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.modificationstation.stationapi.api.entity.player.PlayerHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Block.class)
public class BedrockMixin {
    @Shadow @Final public int id;
    @Shadow @Final public static Block BEDROCK;

    // Terrain asks this for every block side, so it must not allocate a callback.
    @ModifyReturnValue(method = "isSideVisible", at = @At("RETURN"))
    @Environment(EnvType.CLIENT)
    private boolean hideNetherBedrock(boolean visible) {
        if (!visible || !Config.config.disableRenderingNetherBedrock || BEDROCK.id != this.id) return visible;
        PlayerEntity player = PlayerHelper.getPlayerFromGame();
        return player == null || player.dimensionId != -1;
    }
}
