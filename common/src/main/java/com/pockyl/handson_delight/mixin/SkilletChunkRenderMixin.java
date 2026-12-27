package com.pockyl.handson_delight.mixin;

import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.pockyl.handson_delight.client.SkilletSceneVisibility;

/** Fallback for render paths where the library's hidden-block chunk hook is not applied. */
@Mixin(RenderSectionRegion.class)
abstract class SkilletChunkRenderMixin {
    @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true)
    private void handson$hideActiveSkillet(BlockPos pos, CallbackInfoReturnable<BlockState> callback) {
        if (SkilletSceneVisibility.hides(pos)) {
            callback.setReturnValue(Blocks.AIR.defaultBlockState());
        }
    }
}
