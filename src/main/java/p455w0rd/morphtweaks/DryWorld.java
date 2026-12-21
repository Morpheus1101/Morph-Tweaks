package p455w0rd.morphtweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.neoforged.neoforge.event.level.ChunkEvent;

public class DryWorld {
    public static void onChunkLoad(ChunkEvent.Load e) {
        if (!e.isNewChunk() || !MorphTweaks.DRY_WORLD_CLEANUP.get() || !(e.getLevel() instanceof ServerLevel level) || !(e.getChunk() instanceof LevelChunk chunk)) return;
        if (!level.dimension().equals(Level.OVERWORLD)) return;
        var generator = level.getChunkSource().getGenerator();
        boolean morph = generator instanceof NoiseBasedChunkGenerator noise && noise.generatorSettings().is(MorphTweaks.DRY_SETTINGS);
        if (!morph && !MorphTweaks.DRY_ALL_OVERWORLD.get()) return;
        // Work on the chunk directly: never request neighboring chunks during the load event.
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        LevelChunkSection[] sections = chunk.getSections();
        for (int s = 0; s < sections.length; s++) {
            LevelChunkSection section = sections[s];
            if (!section.maybeHas(state -> state.getFluidState().is(FluidTags.WATER) || state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE))) continue;
            int y0 = chunk.getMinBuildHeight() + s * 16;
            for (int y=0;y<16;y++) for (int x=0;x<16;x++) for (int z=0;z<16;z++) {
                BlockState state = section.getBlockState(x,y,z);
                BlockState replacement = null;
                if (state.getFluidState().is(FluidTags.WATER)) {
                    if (state.hasProperty(BlockStateProperties.WATERLOGGED)) replacement=state.setValue(BlockStateProperties.WATERLOGGED,false);
                    else replacement=Blocks.AIR.defaultBlockState();
                } else if (state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) replacement=Blocks.AIR.defaultBlockState();
                if (replacement != null) chunk.setBlockState(pos.set(x0+x,y0+y,z0+z), replacement, false);
            }
        }
        chunk.setUnsaved(true);
    }
}
