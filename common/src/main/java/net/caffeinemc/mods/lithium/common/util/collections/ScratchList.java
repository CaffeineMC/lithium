package net.caffeinemc.mods.lithium.common.util.collections;

import java.util.ArrayList;

/**
 * One reusable list per thread. Use in a try-with-resources block, without shrinking or
 * pre-sizing the list: its final size bounds the retained storage. Neither the list nor
 * any view of it may escape the block.
 */
public final class ScratchList<T> implements AutoCloseable {
    private static final ThreadLocal<ScratchList<?>> LOCAL = ThreadLocal.withInitial(ScratchList::new);
    private static final int MAX_CACHED_SIZE = 1024;

    public final ArrayList<T> list = new ArrayList<>();
    private boolean inUse;

    private ScratchList() {
    }

    @SuppressWarnings("unchecked") // The cached list is empty whenever it is available.
    public static <T> ScratchList<T> acquire() {
        ScratchList<?> scratch = LOCAL.get();
        if (scratch.inUse) {
            return new ScratchList<>(); // Nested calls use their own uncached list.
        }
        scratch.inUse = true;
        return (ScratchList<T>) scratch;
    }

    @Override
    public void close() {
        if (this.inUse) {
            if (this.list.size() > MAX_CACHED_SIZE) {
                LOCAL.remove();
            } else {
                this.list.clear();
            }
            this.inUse = false;
        }
    }
}
