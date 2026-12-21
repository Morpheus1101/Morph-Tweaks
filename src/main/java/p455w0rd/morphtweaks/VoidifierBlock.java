package p455w0rd.morphtweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class VoidifierBlock extends Block implements EntityBlock {
    public VoidifierBlock(Properties properties) { super(properties); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) player.openMenu(new SimpleMenuProvider((id, inv, p) -> {
            SimpleContainer trash=new SimpleContainer(27) {
                @Override public void setItem(int slot, ItemStack stack) { /* intentionally void */ }
                @Override public boolean stillValid(Player who) {return level.getBlockState(pos).is(VoidifierBlock.this) && who.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=64;}
            };
            return ChestMenu.threeRows(id,inv,trash);
        }, Component.translatable("container.morphtweaks.voidifier")));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Entity(pos, state); }
    public static class Entity extends BlockEntity {
        Entity(BlockPos pos, BlockState state) { super(MorphTweaks.VOIDIFIER_BE.get(), pos, state); }
        final IItemHandler items = new IItemHandler() {
            public int getSlots() { return 27; }
            public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return slot >= 0 && slot < getSlots() ? ItemStack.EMPTY : stack; }
            public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
            public int getSlotLimit(int slot) { return 64; }
            public boolean isItemValid(int slot, ItemStack stack) { return slot >= 0 && slot < getSlots(); }
        };
        final IFluidHandler fluids = new IFluidHandler() {
            public int getTanks() { return 1; }
            public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }
            public int getTankCapacity(int tank) { return Integer.MAX_VALUE; }
            public boolean isFluidValid(int tank, FluidStack stack) { return tank == 0; }
            public int fill(FluidStack resource, FluidAction action) { return resource.getAmount(); }
            public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
            public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
        };
        final IEnergyStorage energy = new IEnergyStorage() {
            public int receiveEnergy(int maxReceive, boolean simulate) { return Math.max(0,maxReceive); }
            public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
            public int getEnergyStored() { return 0; }
            public int getMaxEnergyStored() { return Integer.MAX_VALUE; }
            public boolean canExtract() { return false; }
            public boolean canReceive() { return true; }
        };
    }
}
