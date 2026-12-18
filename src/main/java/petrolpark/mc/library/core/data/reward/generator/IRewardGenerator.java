package petrolpark.mc.library.core.data.reward.generator;

import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.serialization.Codec;

import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import petrolpark.mc.library.core.data.reward.IReward;
import petrolpark.mc.library.registry.PetrolparkRegistries;
import petrolpark.mc.library.util.DataValidationHelper;

@ParametersAreNonnullByDefault
public interface IRewardGenerator extends LootContextUser {

    /**
     * Use {@link IRewardGenerator#DIRECT_CODEC} instead.
     */
    static final Codec<IRewardGenerator> TYPED_CODEC = PetrolparkRegistries.REWARD_GENERATOR_TYPES
        .byNameCodec()
        .dispatch("reward_generator_type", IRewardGenerator::getType, RewardGeneratorType::codec);

    public static final Codec<IRewardGenerator> DIRECT_CODEC = Codec.lazyInitialized(() -> Codec.withAlternative(TYPED_CODEC, DirectRewardGenerator.INLINE_CODEC));

    public static final Codec<Holder<IRewardGenerator>> CODEC = RegistryFileCodec.create(PetrolparkRegistries.Keys.REWARD_GENERATOR, DIRECT_CODEC);
    
    public Stream<Holder<IReward>> generate(LootContext context);

    public RewardGeneratorType getType();

    /**
     * Validate the {@link LootContextParams} used by the {@link IRewardGenerator#generate generated Rewards} <b>at the point the Rewards are granted</b>
     * @param context The context with the params with which the generated rewards will be called
     */
    public void validateRewards(ValidationContext context);

    public static void validateHolderRewards(Holder<IRewardGenerator> holder, ValidationContext context, String childString) {
        DataValidationHelper.validateHolder(holder, context, childString, IRewardGenerator::validateRewards);
    };
};
