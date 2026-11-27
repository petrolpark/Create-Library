package petrolpark.mc.library.core.registrate.dataGen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nonnull;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateLookupFillerProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.RegistrySetBuilder.RegistryBootstrap;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

public abstract class RegistrateDatapackBuiltinEntriesProvider<T> extends DatapackBuiltinEntriesProvider implements RegistrateLookupFillerProvider {

    protected final AbstractRegistrate<?> registrate;
    protected final ResourceKey<Registry<T>> registryKey;
    protected final Bootstrap<T> bootstrap;

    protected RegistrateDatapackBuiltinEntriesProvider(AbstractRegistrate<?> parent, PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ResourceKey<Registry<T>> registryKey, Bootstrap<T> bootstrap) {
        // Don't build the patched lookup until the bootstrap has been populated
        super(output, registries.thenCombine(bootstrap.populated, (provider, v) -> provider), new RegistrySetBuilder().add(registryKey, bootstrap), Collections.singleton(parent.getModid()));
        this.registrate = parent;
        this.registryKey = registryKey;
        this.bootstrap = bootstrap;
        registrate.genData(getProviderType(), this); // Collect entries now rather than in run(), so the patched lookup always contains them
        bootstrap.populated.complete(null);
    };

    public abstract ProviderType<? extends RegistrateDatapackBuiltinEntriesProvider<T>> getProviderType();

    @Override
    public CompletableFuture<HolderLookup.Provider> getFilledProvider() {
        return getRegistryProvider();
    };

    public RegistrateDatapackBuiltinEntriesProvider<T> addCallback(RegistryBootstrap<T> bootstrap) {
        this.bootstrap.children.add(bootstrap);
        return this;
    };

    public RegistrateDatapackBuiltinEntriesProvider<T> register(ResourceLocation name, T entry) {
        return addCallback(ctx -> ctx.register(createKey(name), entry));
    };

    public ResourceKey<T> createKey(ResourceLocation location) {
        return ResourceKey.create(registryKey, location);
    };

    @Override
    public LogicalSide getSide() {
        return LogicalSide.SERVER;
    };

    public static class Bootstrap<T> implements RegistryBootstrap<T> {

        protected final List<RegistryBootstrap<T>> children = new ArrayList<>();
        protected final CompletableFuture<Void> populated = new CompletableFuture<>();

        @Override
        public void run(@Nonnull BootstrapContext<T> context) {
            children.forEach(b -> b.run(context));
        };

    };
    
};
