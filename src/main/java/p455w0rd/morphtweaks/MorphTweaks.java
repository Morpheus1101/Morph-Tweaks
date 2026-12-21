package p455w0rd.morphtweaks;

import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.network.chat.Component;
import java.util.function.Supplier;

@Mod(MorphTweaks.ID)
public class MorphTweaks {
    public static final String ID = "morphtweaks";
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final Supplier<Block> VOIDIFIER = BLOCKS.register("voidifier", () -> new VoidifierBlock(BlockBehaviour.Properties.of().strength(3.0f, 6.0f)));
    public static final Supplier<Block> ENCHANTER = BLOCKS.register("enchanter", () -> new EnchanterBlock(BlockBehaviour.Properties.of().strength(5.0f, 1200.0f).noOcclusion()));
    public static final Supplier<Block> FAKE_AIR = BLOCKS.register("fake_air", () -> new Block(BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable().strength(-1.0f, 3600000.0f)));
    public static final Supplier<Item> WAND = ITEMS.register("capture_wand", () -> new CaptureWand(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> VOIDIFIER_ITEM = ITEMS.register("voidifier", () -> new BlockItem(VOIDIFIER.get(), new Item.Properties()));
    public static final Supplier<Item> ENCHANTER_ITEM = ITEMS.register("enchanter", () -> new BlockItem(ENCHANTER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<VoidifierBlock.Entity>> VOIDIFIER_BE = BLOCK_ENTITIES.register("voidifier", () -> BlockEntityType.Builder.of(VoidifierBlock.Entity::new, VOIDIFIER.get()).build(null));
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES = DeferredRegister.create(BuiltInRegistries.BIOME_SOURCE, ID);
    static { BIOME_SOURCES.register("dry_biomes", () -> DryBiomeSource.CODEC); }
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue DISABLE_INFINITE_WATER, DISABLE_HOSTILE_CAPTURE, DRY_WORLD_CLEANUP, DRY_ALL_OVERWORLD, DISABLE_BIOME_REPLACEMENT;
    static {
        var b = new ModConfigSpec.Builder();
        DISABLE_INFINITE_WATER = b.comment("Prevent vanilla-style replenishing water source blocks.").define("DisableInfiniteWater", true);
        DISABLE_HOSTILE_CAPTURE = b.comment("Prevent the Mob Capture Wand capturing hostile mobs.").define("DisableHostileMobCapture", true);
        DISABLE_BIOME_REPLACEMENT = b.comment("Keep the vanilla ocean and river biome identities in MorphCraft (the terrain still stays dry). Restart required.").define("DisableVanillaBiomeReplacement", false);
        DRY_WORLD_CLEANUP = b.comment("Remove water and waterlogging generated in new MorphCraft chunks. Does not remove player-placed water.").define("DryWorldCleanup", true);
        DRY_ALL_OVERWORLD = b.comment("Apply the new-chunk dry cleanup to other Overworld generators too (e.g. Lost Cities or Biomes O' Plenty). Existing chunks are untouched.").define("DryAllOverworld", false);
        SPEC = b.build();
    }
    static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.morphtweaks.main")).icon(() -> new ItemStack(WAND.get())).displayItems((p,o) -> {
        o.accept(WAND.get()); o.accept(VOIDIFIER_ITEM.get()); o.accept(ENCHANTER_ITEM.get());
    }).build());
    public static final ResourceKey<NoiseGeneratorSettings> DRY_SETTINGS = ResourceKey.create(Registries.NOISE_SETTINGS, id("morphcraft"));
    public MorphTweaks(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus); ITEMS.register(modBus); BLOCK_ENTITIES.register(modBus); TABS.register(modBus); BIOME_SOURCES.register(modBus);
        modBus.addListener(this::capabilities);
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        NeoForge.EVENT_BUS.addListener(this::fluidSource);
        NeoForge.EVENT_BUS.addListener(CaptureWand::interact);
        NeoForge.EVENT_BUS.addListener(DryWorld::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(SoulBound::onDrops);
        NeoForge.EVENT_BUS.addListener(SoulBound::onClone);
    }
    private void capabilities(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VOIDIFIER_BE.get(), (be, side) -> be.items);
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VOIDIFIER_BE.get(), (be, side) -> be.fluids);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, VOIDIFIER_BE.get(), (be, side) -> be.energy);
    }
    private void fluidSource(CreateFluidSourceEvent e) {
        if (DISABLE_INFINITE_WATER.get() && e.getFluidState().is(FluidTags.WATER)) e.setCanConvert(false);
    }
}
