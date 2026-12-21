package p455w0rd.morphtweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class CaptureWand extends Item {
    private static final String MOB = "CapturedMob";
    public CaptureWand(Properties p) { super(p); }
    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
    private static boolean filled(ItemStack stack) { return data(stack).contains(MOB, 10); }
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getItemStack().getItem() instanceof CaptureWand wand) || !(event.getTarget() instanceof LivingEntity target)) return;
        InteractionResult result=wand.interactLivingEntity(event.getItemStack(),event.getEntity(),target,event.getHand());
        if (result!=InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }
    @Override public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Mob mob) || !mob.isAlive() || mob.isPassenger() || mob.isVehicle() || filled(stack)) return InteractionResult.PASS;
        if (MorphTweaks.DISABLE_HOSTILE_CAPTURE.get() && mob instanceof Enemy) return InteractionResult.FAIL;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        CompoundTag entity = new CompoundTag();
        if (!mob.save(entity)) return InteractionResult.FAIL;
        if (entity.size() == 0 || !entity.contains("id") || entity.toString().length() > 1000000) return InteractionResult.FAIL;
        for (String k : List.of("UUID", "Pos", "Motion", "Rotation", "Passengers", "Leash", "PortalCooldown", "FallDistance")) entity.remove(k);
        CompoundTag tag = data(stack);
        tag.put(MOB, entity);
        tag.putString("CapturedName", mob.getDisplayName().getString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
        // Always remove the original (including in creative) to prevent cloning mobs.
        mob.discard();
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (!filled(stack)) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Player player = context.getPlayer();
        if (player == null || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), stack)) return InteractionResult.FAIL;
        CompoundTag tag = data(stack);
        var mob = EntityType.create(tag.getCompound(MOB), level).orElse(null);
        if (!(mob instanceof Mob)) return InteractionResult.FAIL;
        Vec3 center = Vec3.atBottomCenterOf(pos);
        mob.moveTo(center.x, center.y, center.z, player.getYRot(), 0);
        if (!level.getWorldBorder().isWithinBounds(mob.getBoundingBox()) || !level.noCollision(mob) || !level.addFreshEntity(mob)) return InteractionResult.FAIL;
        tag.remove(MOB); tag.remove("CapturedName");
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA); else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = data(stack);
        if (filled(stack)) tooltip.add(Component.translatable("tooltip.morphtweaks.captured", tag.getString("CapturedName")));
        else tooltip.add(Component.translatable("tooltip.morphtweaks.empty"));
    }
}
