package petrolpark.mc.library.core.world.effect;

import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import petrolpark.mc.library.core.registrate.builder.MobEffectBuilder;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

public class SimpleMobEffect extends MobEffect {

    @Nullable
    protected final Supplier<? extends ParticleOptions> particle;

    public SimpleMobEffect(MobEffectCategory category, int color) {
        super(category, color);
        this.particle = null;
    };

    public SimpleMobEffect(MobEffectCategory category, int color, ParticleOptions particle) {
        super(category, color, particle);
        this.particle = null;
    };

    /**
     * @param particle Resolved lazily, as Mob Effects are registered before Particle Types
     */
    public SimpleMobEffect(MobEffectCategory category, int color, Supplier<? extends ParticleOptions> particle) {
        super(category, color);
        this.particle = particle;
    };

    @Override
    public ParticleOptions createParticleOptions(@Nonnull MobEffectInstance effect) {
        return particle == null ? super.createParticleOptions(effect) : particle.get();
    };

    public static final MobEffectBuilder.Factory<SimpleMobEffect> withParticle(Supplier<? extends ParticleOptions> particle) {
        return (category, color) -> new SimpleMobEffect(category, color, particle);
    };
};
