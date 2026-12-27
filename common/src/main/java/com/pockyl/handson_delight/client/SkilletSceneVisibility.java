package com.pockyl.handson_delight.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Keeps the skillet's baked block model out of chunk meshes while its Diegesis scene is active.
 * The concurrent position set bridges the client render thread and asynchronous section compilation.
 */
public final class SkilletSceneVisibility {
    private static final Set<Long> ACTIVE = ConcurrentHashMap.newKeySet();

    private SkilletSceneVisibility() {
    }

    /** Called on the client thread; packed positions are safe to read on chunk-builder threads. */
    public static void update(Level level, BlockPos pos, boolean active) {
        boolean changed = active ? ACTIVE.add(pos.asLong()) : ACTIVE.remove(pos.asLong());
        if (changed && level != null && level.isClientSide()) {
            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    /** Called by the chunk-region mixin while the baked block model is being compiled. */
    public static boolean hides(BlockPos pos) {
        return ACTIVE.contains(pos.asLong());
    }
}
