package p455w0rd.morphtweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class EnchanterBlock extends Block {
    public EnchanterBlock(Properties properties) { super(properties); }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(0,0,0,16,12,16);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) player.openMenu(new SimpleMenuProvider((id,inv,p)->new EnchanterMenu(id,inv,ContainerLevelAccess.create(level,pos)),Component.translatable("container.morphtweaks.enchanter")));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
