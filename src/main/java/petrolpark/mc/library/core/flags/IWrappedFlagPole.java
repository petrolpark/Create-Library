package petrolpark.mc.library.core.flags;

import java.util.stream.Stream;

import net.minecraft.core.Holder;

/**
 * An {@link IFlagPole} which delegates all behaviour to another {@link IFlagPole}.
 * Implementations may override individual methods to alter specific behaviour.
 */
public interface IWrappedFlagPole<OBJECT, STACK> extends IFlagPole<OBJECT, STACK> {

    public IFlagPole<OBJECT, STACK> getWrappedFlagPole();

    @Override
    public default Flaggable<? super OBJECT, ? super STACK> getFlaggable() {
        return getWrappedFlagPole().getFlaggable();
    };

    @Override
    public default OBJECT getStackType() {
        return getWrappedFlagPole().getStackType();
    };

    @Override
    public default double getAmount() {
        return getWrappedFlagPole().getAmount();
    };

    @Override
    public default void save() {
        getWrappedFlagPole().save();
    };

    @Override
    public default boolean has(Holder<Flag> flagHolder) {
        return getWrappedFlagPole().has(flagHolder);
    };

    @Override
    public default boolean hasAnyFlag() {
        return getWrappedFlagPole().hasAnyFlag();
    };

    @Override
    public default boolean hasAnyExtrinsicFlag() {
        return getWrappedFlagPole().hasAnyExtrinsicFlag();
    };

    @Override
    public default Stream<Holder<Flag>> streamAllFlags() {
        return getWrappedFlagPole().streamAllFlags();
    };

    @Override
    public default Stream<Holder<Flag>> streamOrphanExtrinsicFlags() {
        return getWrappedFlagPole().streamOrphanExtrinsicFlags();
    };

    @Override
    public default Stream<Holder<Flag>> streamShownFlags() {
        return getWrappedFlagPole().streamShownFlags();
    };

    @Override
    public default Stream<Holder<Flag>> streamShownAbsentFlags() {
        return getWrappedFlagPole().streamShownAbsentFlags();
    };

    @Override
    public default boolean flag(Holder<Flag> flagHolder) {
        return getWrappedFlagPole().flag(flagHolder);
    };

    @Override
    public default boolean flagAll(Stream<Holder<Flag>> flagsStream) {
        return getWrappedFlagPole().flagAll(flagsStream);
    };

    @Override
    public default boolean unflag(Holder<Flag> flagHolder) {
        return getWrappedFlagPole().unflag(flagHolder);
    };

    @Override
    public default boolean unflagOnly(Holder<Flag> flagHolder) {
        return getWrappedFlagPole().unflagOnly(flagHolder);
    };

    @Override
    public default boolean clearFlags() {
        return getWrappedFlagPole().clearFlags();
    };

    @Override
    public default boolean isIntrinsic(Holder<Flag> flagHolder) {
        return getWrappedFlagPole().isIntrinsic(flagHolder);
    };

    @Override
    public default Stream<Holder<Flag>> streamIntrinsicFlags() {
        return getWrappedFlagPole().streamIntrinsicFlags();
    };

    @Override
    public default Stream<Holder<Flag>> streamShownIfAbsentFlags() {
        return getWrappedFlagPole().streamShownIfAbsentFlags();
    };

};
