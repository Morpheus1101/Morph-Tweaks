package test.morphtweaks;
import p455w0rd.morphtweaks.*;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
@Mod("morphtweakstest")
public class SmokeTest {
    public SmokeTest() {NeoForge.EVENT_BUS.addListener(this::run);}
    private void check(boolean value,String label) {
        if(!value) throw new AssertionError(label);
        System.out.println("MORPHTWEAKS_TEST PASS "+label);
    }
    private void run(ServerStartedEvent e) {
        try {
            ServerLevel l=e.getServer().overworld();
            BlockPos base=l.getSharedSpawnPos().offset(20,10,0);
            l.getChunkAt(base);
            l.setBlockAndUpdate(base,MorphTweaks.VOIDIFIER.get().defaultBlockState());
            var i=l.getCapability(Capabilities.ItemHandler.BLOCK,base,Direction.NORTH);
            var f=l.getCapability(Capabilities.FluidHandler.BLOCK,base,Direction.SOUTH);
            var power=l.getCapability(Capabilities.EnergyStorage.BLOCK,base,Direction.UP);
            check(i!=null&&i.insertItem(0,new ItemStack(Items.COBBLESTONE,64),true).isEmpty()&&i.insertItem(0,new ItemStack(Items.COBBLESTONE,64),false).isEmpty()&&i.getStackInSlot(0).isEmpty()&&i.extractItem(0,64,false).isEmpty(),"Voidifier items");
            check(f!=null&&f.fill(new FluidStack(Fluids.WATER,1000),FluidAction.SIMULATE)==1000&&f.fill(new FluidStack(Fluids.WATER,1000),FluidAction.EXECUTE)==1000&&f.drain(1000,FluidAction.EXECUTE).isEmpty(),"Voidifier fluids");
            check(power!=null&&power.receiveEnergy(10000,true)==10000&&power.receiveEnergy(10000,false)==10000&&power.getEnergyStored()==0&&power.extractEnergy(10000,false)==0,"Voidifier FE");
            var p=FakePlayerFactory.getMinecraft(l);
            p.moveTo(base.getX()+0.5,base.getY()+1,base.getZ()+0.5,0,0);
            p.getInventory().clearContent();
            p.experienceLevel=40;
            l.setBlockAndUpdate(base.above(),MorphTweaks.ENCHANTER.get().defaultBlockState());
            var menu=new EnchanterMenu(1,p.getInventory(),ContainerLevelAccess.create(l,base.above()));
            menu.getSlot(0).set(new ItemStack(Items.WRITABLE_BOOK));
            menu.getSlot(2).set(new ItemStack(Items.REDSTONE,12));
            menu.getSlot(4).set(new ItemStack(Items.LAPIS_LAZULI,3));
            var preview=menu.getSlot(8).getItem();
            check(preview.is(Items.ENCHANTED_BOOK)&&!preview.getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY).isEmpty(),"Enchanter result component");
            var result=menu.quickMoveStack(p,8);
            check(result.is(Items.ENCHANTED_BOOK)&&p.experienceLevel==35&&menu.getSlot(0).getItem().isEmpty()&&menu.getSlot(2).getItem().isEmpty()&&menu.getSlot(4).getItem().isEmpty()&&menu.getSlot(8).getItem().isEmpty(),"Enchanter payment and no duplicate");
            var cow=EntityType.COW.create(l);
            cow.moveTo(base.getX()+4.5,base.getY()+1,base.getZ()+0.5,0,0);
            l.addFreshEntity(cow);
            ItemStack wand=new ItemStack(MorphTweaks.WAND.get());
            p.setItemInHand(InteractionHand.MAIN_HAND,wand);
            check(((CaptureWand)wand.getItem()).interactLivingEntity(wand,p,cow,InteractionHand.MAIN_HAND).consumesAction()&&cow.isRemoved()&&wand.has(DataComponents.CUSTOM_DATA),"Wand capture and removal");
            BlockPos release=base.offset(5,0,0);
            l.setBlockAndUpdate(release,Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(release.above(),Blocks.AIR.defaultBlockState());
            l.setBlockAndUpdate(release.above(2),Blocks.AIR.defaultBlockState());
            var context=new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(release),Direction.UP,release,false));
            check(((CaptureWand)wand.getItem()).useOn(context).consumesAction()&&!wand.has(DataComponents.CUSTOM_DATA),"Wand release and clear");
            var enchant=l.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT,MorphTweaks.id("soul_bound")));
            ItemStack tool=new ItemStack(Items.DIAMOND_PICKAXE);tool.enchant(enchant,1);
            check(SoulBound.isSoulBound(tool),"Soul Bound registry and component");
            
            var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"SoulBoundTest");
            var oldPlayer=new net.minecraft.server.level.ServerPlayer(e.getServer(),l,profile,net.minecraft.server.level.ClientInformation.createDefault());
            var newPlayer=new net.minecraft.server.level.ServerPlayer(e.getServer(),l,profile,net.minecraft.server.level.ClientInformation.createDefault());
            var drops=new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            drops.add(new net.minecraft.world.entity.item.ItemEntity(l,0,100,0,tool));
            drops.add(new net.minecraft.world.entity.item.ItemEntity(l,0,100,0,new ItemStack(Items.STONE)));
            SoulBound.onDrops(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(oldPlayer,l.damageSources().generic(),drops,true));
            check(drops.size()==1&&drops.get(0).getItem().is(Items.STONE),"Soul Bound removes only enchanted drops");
            SoulBound.onClone(new net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone(newPlayer,oldPlayer,true));
            check(newPlayer.getInventory().contains(tool),"Soul Bound restores enchanted item to respawn inventory");
            var fluidEvent=new net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent(l,base,Blocks.WATER.defaultBlockState());
            NeoForge.EVENT_BUS.post(fluidEvent);
            check(!fluidEvent.canConvert(),"Infinite water source cancellation");
            for(var r:EnchanterRecipes.RECIPES){
                if(!net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(r.ingredient())))throw new AssertionError("Missing ingredient "+r.ingredient());
                if(!l.registryAccess().registryOrThrow(Registries.ENCHANTMENT).containsKey(net.minecraft.resources.ResourceLocation.parse(r.enchantment())))throw new AssertionError("Missing enchantment "+r.enchantment());
            }
            check(EnchanterRecipes.RECIPES.size()==87,"All 87 original enchanter recipes resolve");
            System.out.println("MORPHTWEAKS_TEST ALL PASS");
        } catch(Throwable ex) {System.out.println("MORPHTWEAKS_TEST FAILED");ex.printStackTrace();}
    }
}
