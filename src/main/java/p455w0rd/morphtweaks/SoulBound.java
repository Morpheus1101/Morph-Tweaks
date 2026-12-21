package p455w0rd.morphtweaks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.common.util.FakePlayer;

public class SoulBound {
    private static final String KEY = "morphtweaks_soulbound";
    private static boolean enchanted(ItemEnchantments ench) {
        return ench.keySet().stream().anyMatch(h -> h.unwrapKey().map(k -> k.location().equals(MorphTweaks.id("soul_bound"))).orElse(false));
    }
    public static boolean isSoulBound(ItemStack stack) {
        return enchanted(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)) || enchanted(stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
    }
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer || p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        CompoundTag persistent = p.getPersistentData();
        ListTag saved = persistent.getList(KEY, Tag.TAG_COMPOUND);
        var it = e.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity item = it.next();
            if (isSoulBound(item.getItem())) {
                saved.add(item.getItem().save(p.registryAccess()));
                it.remove();
            }
        }
        if (!saved.isEmpty()) persistent.put(KEY,saved);
    }
    public static void onClone(PlayerEvent.Clone e) {
        if (!e.isWasDeath() || !(e.getEntity() instanceof ServerPlayer p)) return;
        var saved = e.getOriginal().getPersistentData().getList(KEY, Tag.TAG_COMPOUND);
        for (Tag nbt : saved) {
            ItemStack stack = ItemStack.parseOptional(p.registryAccess(), (CompoundTag)nbt);
            if (!stack.isEmpty() && !p.getInventory().add(stack)) p.drop(stack,false);
        }
        e.getOriginal().getPersistentData().remove(KEY);
        p.getPersistentData().remove(KEY);
    }
}
