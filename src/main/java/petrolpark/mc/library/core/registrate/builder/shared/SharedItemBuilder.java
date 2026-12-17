package petrolpark.mc.library.core.registrate.builder.shared;

import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.ItemCapability;
import petrolpark.mc.library.core.registrate.AbstractPetrolparkRegistrate;
import petrolpark.mc.library.core.registrate.builder.PetrolparkItemBuilder;
import petrolpark.mc.library.shared.SharedFeatureFlag;

@ParametersAreNonnullByDefault
public class SharedItemBuilder<T extends Item, P> extends PetrolparkItemBuilder<T, P> {

    protected final SharedFeatureFlag featureFlag;

    public SharedItemBuilder(AbstractPetrolparkRegistrate<?> owner, P parent, SharedFeatureFlag featureFlag, String name, BuilderCallback callback, NonNullFunction<Properties, T> factory) {
        super(owner, parent, name, callback, factory);
        this.featureFlag = featureFlag;
    };

    @Override
    public <CAP, CTX> SharedItemBuilder<T, P> capability(ItemCapability<CAP, CTX> capability, NonNullFunction<T, ICapabilityProvider<ItemStack, CTX, CAP>> provider) {
        if (featureFlag.enabled()) super.capability(capability, provider);
        return this;
    };
    
    @Override
    public ItemBuilder<T, P> onRegister(NonNullConsumer<? super T> callback) {
        if (featureFlag == null || !featureFlag.enabled()) return this;
        return super.onRegister(callback);
    };

    @Override
    public SharedItemBuilder<T, P> color(NonNullSupplier<Supplier<ItemColor>> colorHandler) {
        if (featureFlag.enabled()) super.color(colorHandler);
        return this;
    };
    
};
