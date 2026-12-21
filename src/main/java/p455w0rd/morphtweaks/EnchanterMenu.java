package p455w0rd.morphtweaks;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import java.util.List;

public class EnchanterMenu extends AbstractContainerMenu {
    private final Player player;
    private final ContainerLevelAccess access;
    private final SimpleContainer input = new SimpleContainer(3) {
        @Override public void setChanged() { super.setChanged(); EnchanterMenu.this.slotsChanged(this); }
    };
    private final SimpleContainer output = new SimpleContainer(1);
    private final SimpleContainer blocked = new SimpleContainer(5);
    private EnchanterRecipes.Recipe current;
    private boolean crafting;
    public EnchanterMenu(int id, Inventory inv, ContainerLevelAccess access) {
        // Use the vanilla one-row chest protocol for client compatibility.
        super(MenuType.GENERIC_9x1,id);
        this.player=inv.player; this.access=access;
        for (int i=0, b=0; i<9; i++) {
            int x=8+i*18;
            if (i==0) addSlot(new Slot(input,0,x,18) {
                @Override public boolean mayPlace(ItemStack stack) {return stack.is(Items.WRITABLE_BOOK);}
            });
            else if (i==2) addSlot(new Slot(input,1,x,18) {
                @Override public boolean mayPlace(ItemStack stack) {return EnchanterRecipes.valid(stack);}
            });
            else if (i==4) addSlot(new Slot(input,2,x,18) {
                @Override public boolean mayPlace(ItemStack stack) {return stack.is(Items.LAPIS_LAZULI);}
            });
            else if (i==8) addSlot(new Slot(output,0,x,18) {
                @Override public boolean mayPlace(ItemStack stack) {return false;}
                @Override public boolean mayPickup(Player p) { return canCraft(); }
                @Override public void onTake(Player p,ItemStack stack) { consume(); super.onTake(p,stack); }
            });
            else addSlot(new Slot(blocked,b++,x,18) {
                @Override public boolean mayPlace(ItemStack stack) {return false;}
                @Override public boolean mayPickup(Player p) {return false;}
            });
        }
        for(int y=0;y<3;y++) for(int x=0;x<9;x++) addSlot(new Slot(inv,x+y*9+9,8+x*18,49+y*18));
        for(int x=0;x<9;x++) addSlot(new Slot(inv,x,8+x*18,107));
    }
    @Override public boolean stillValid(Player p) {return stillValid(access,p,MorphTweaks.ENCHANTER.get());}
    @Override public void slotsChanged(Container container) {
        if (crafting || player==null || player.level().isClientSide) return;
        var previous=current;
        current = input.getItem(0).is(Items.WRITABLE_BOOK) && input.getItem(2).is(Items.LAPIS_LAZULI)
            ? EnchanterRecipes.find(input.getItem(1),input.getItem(2).getCount()) : null;
        ItemStack result=ItemStack.EMPTY;
        if (current!=null) {
            var registry=player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            var holder=registry.getHolder(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.parse(current.enchantment())));
            if (holder.isPresent()) {
                result=new ItemStack(Items.ENCHANTED_BOOK);
                ItemEnchantments.Mutable enchants=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                enchants.set(holder.get(),current.level());
                result.set(DataComponents.STORED_ENCHANTMENTS,enchants.toImmutable());
            }
        }
        output.setItem(0,result);
        if(current!=null && current!=previous) player.displayClientMessage(Component.translatable("message.morphtweaks.enchanter_cost",current.xp()),true);
        broadcastChanges();
    }
    private boolean canCraft() {return current!=null && !output.getItem(0).isEmpty() && (player.getAbilities().instabuild || player.experienceLevel>=current.xp());}
    private void consume() {
        if (current==null) return;
        var recipe=current;
        crafting=true;
        try {
            if (!player.getAbilities().instabuild) player.giveExperienceLevels(-recipe.xp());
            input.removeItem(0,1);
            input.removeItem(1,recipe.count());
            input.removeItem(2,recipe.lapis());
        } finally {crafting=false;}
        slotsChanged(input);
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot) {return slot.container!=output && super.canTakeItemForPickAll(stack,slot);}
    @Override public ItemStack quickMoveStack(Player p,int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem();
        ItemStack copy=stack.copy();
        if(index==8) {
            if (!moveItemStackTo(stack,9,45,true)) return ItemStack.EMPTY;
            consume();
            return copy;
        }
        if(index<9) {
            if(!moveItemStackTo(stack,9,45,true)) return ItemStack.EMPTY;
        } else {
            int target=stack.is(Items.WRITABLE_BOOK)?0:stack.is(Items.LAPIS_LAZULI)?4:EnchanterRecipes.valid(stack)?2:-1;
            if(target<0 || !moveItemStackTo(stack,target,target+1,false)) return ItemStack.EMPTY;
        }
        if(stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if(stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(p,stack);
        slotsChanged(input);
        return copy;
    }
    @Override public void removed(Player p) {
        super.removed(p);
        if (!p.level().isClientSide) clearContainer(p,input);
        output.clearContent();
    }
}
