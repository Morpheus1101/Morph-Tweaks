package p455w0rd.morphtweaks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import java.util.stream.Stream;

/** Preserve the delegate's noise coordinates and replace ocean/river biome identities. */
public final class DryBiomeSource extends BiomeSource {
    public static final MapCodec<DryBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        BiomeSource.CODEC.fieldOf("delegate").forGetter(s -> s.delegate),
        Biome.CODEC.fieldOf("replacement").forGetter(s -> s.replacement)
    ).apply(i, DryBiomeSource::new));
    private final BiomeSource delegate;
    private final Holder<Biome> replacement;
    public DryBiomeSource(BiomeSource delegate, Holder<Biome> replacement) {
        this.delegate=delegate;this.replacement=replacement;
    }
    @Override protected MapCodec<? extends BiomeSource> codec() {return CODEC;}
    private Holder<Biome> replace(Holder<Biome> biome) {
        if (MorphTweaks.DISABLE_BIOME_REPLACEMENT.get()) return biome;
        return biome.unwrapKey().filter(k -> k.location().getNamespace().equals("minecraft"))
            .filter(k -> k.location().getPath().endsWith("ocean") || k.location().getPath().equals("river") || k.location().getPath().equals("frozen_river"))
            .map(k -> replacement).orElse(biome);
    }
    @Override protected Stream<Holder<Biome>> collectPossibleBiomes() {return delegate.possibleBiomes().stream().map(this::replace);}
    @Override public Holder<Biome> getNoiseBiome(int x,int y,int z,Climate.Sampler sampler) {return replace(delegate.getNoiseBiome(x,y,z,sampler));}
}
