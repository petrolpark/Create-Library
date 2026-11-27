package petrolpark.mc.library.compat.create.shared.content.processing.basinLid;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.data.recipe.ProcessingRecipeGen;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.create.core.data.recipe.AdvancedBasinRecipe;
import petrolpark.mc.library.compat.create.core.data.recipe.AdvancedProcessingRecipe;
import petrolpark.mc.library.compat.create.core.data.recipe.AdvancedProcessingRecipeParams;
import petrolpark.mc.library.compat.create.shared.registry.SharedCreateRecipeTypes;

public class LiddedBasinRecipe extends AdvancedBasinRecipe {

    public static final MapCodec<LiddedBasinRecipe> CODEC = ProcessingRecipe.codec(LiddedBasinRecipe::new, LiddedBasinRecipe.Params.CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, LiddedBasinRecipe> STREAM_CODEC = ProcessingRecipe.streamCodec(LiddedBasinRecipe::new, LiddedBasinRecipe.Params.STREAM_CODEC);

    public final boolean bubbles;

    public static LiddedBasinRecipe.Builder builder() {
        return builder(Petrolpark.asResource("dont_register_me"));
    };

    public static final LiddedBasinRecipe.Builder builder(ResourceLocation id) {
        return new LiddedBasinRecipe.Builder(id);
    };

    protected static final LiddedBasinRecipe create(LiddedBasinRecipe.Params params) {
        return new LiddedBasinRecipe(params);
    };

    protected LiddedBasinRecipe(ProcessingRecipeParams params) {
        super(SharedCreateRecipeTypes.LIDDED_BASIN, params);
        if (params instanceof LiddedBasinRecipe.Params properParams) {
            bubbles = properParams.bubbles();
        } else {
            throw new IllegalStateException("Not Lidded Basin Recipe Params");
        };
    };

    public boolean bubbles() {
        return bubbles;
    };

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (processingDuration <= 0) errors.add("Recipe does not specify a positive duration.");
        return errors;
    };

    protected static class Params extends AdvancedProcessingRecipeParams {

        public static final MapCodec<ProcessingRecipeParams> CODEC = RecordCodecBuilder.<LiddedBasinRecipe.Params>mapCodec(instance -> instance.group(
            advancedCodec(LiddedBasinRecipe.Params::new).forGetter(Function.identity()),
            Codec.BOOL.optionalFieldOf("bubbles", true).forGetter(LiddedBasinRecipe.Params::bubbles)
        ).apply(instance, (params, bubbles) -> {
            params.bubbles = bubbles;
            return params;
        })).<ProcessingRecipeParams>flatXmap(
            DataResult::success,
            params -> params instanceof LiddedBasinRecipe.Params properParams ? DataResult.success(properParams) : DataResult.error(() -> "Not Lidden Basin Recipe Params")
        );

	    public static final StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipeParams> STREAM_CODEC = streamCodec(LiddedBasinRecipe.Params::new);

        protected boolean bubbles;

        public final boolean bubbles() {
            return bubbles;
        };

        @Override
        protected void encode(RegistryFriendlyByteBuf buffer) {
            super.encode(buffer);
            ByteBufCodecs.BOOL.encode(buffer, bubbles);
        };

        @Override
        protected void decode(RegistryFriendlyByteBuf buffer) {
            super.decode(buffer);
            bubbles = ByteBufCodecs.BOOL.decode(buffer);
        };
    };
  
    public static class Serializer implements RecipeSerializer<LiddedBasinRecipe> {

		@Override
		public MapCodec<LiddedBasinRecipe> codec() {
			return CODEC;
		};

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, LiddedBasinRecipe> streamCodec() {
			return STREAM_CODEC;
		};

	};

    public static class Builder extends AdvancedProcessingRecipe.AbstractBasinBuilder<LiddedBasinRecipe, LiddedBasinRecipe.Builder> {

        public Builder(ResourceLocation recipeId) {
            super(LiddedBasinRecipe::new, recipeId);
        };

        @Override
        protected LiddedBasinRecipe.Params createParams() {
            return new LiddedBasinRecipe.Params();
        };

        @Override
        public LiddedBasinRecipe.Builder self() {
            return this;
        };

        public LiddedBasinRecipe.Builder withBubbles() {
            ((LiddedBasinRecipe.Params)params).bubbles = true;
            return self();
        };

    };

    /**
     * The base class for Lidded Basin recipe generation.
     * Addons should extend this and use the {@link ProcessingRecipeGen#create} methods to make recipes.
     */
    public static abstract class Gen extends ProcessingRecipeGen<ProcessingRecipeParams, LiddedBasinRecipe, LiddedBasinRecipe.Builder> {

        public Gen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String defaultNamespace) {
            super(output, registries, defaultNamespace);
        };

        @Override
        protected IRecipeTypeInfo getRecipeType() {
            return SharedCreateRecipeTypes.LIDDED_BASIN;
        };

        @Override
        protected LiddedBasinRecipe.Builder getBuilder(ResourceLocation id) {
            return builder(id);
        };

    };
};
