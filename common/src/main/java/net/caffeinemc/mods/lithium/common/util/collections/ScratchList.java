package net.caffeinemc.mods.lithium.common.util.collections;

import java.util.ArrayList;

/**
 * One spare list per thread. Use in a try-with-resources block without shrinking or
 * pre-sizing the list: its final size bounds the retained storage. No views may escape.
 */
public final class ScratchList<T> implements AutoCloseable {
    private static final ThreadLocal<ScratchList<?>> SPARE = new ThreadLocal<>();
    private static final int MAX_CACHED_SIZE = 1024;

    public final ArrayList<T> list = new ArrayList<>();

    private ScratchList() {
    }

    @SuppressWarnings("unchecked") // Only empty lists are returned to the pool.
    public static <T> ScratchList<T> acquire() {
        ScratchList<?> scratch = SPARE.get();
        if (scratch == null) {
            return new ScratchList<>();
        }
        SPARE.set(null); // A nested query must not see the outer query's list.
        return (ScratchList<T>) scratch;
    }

    @Override
    public void close() {
        if (this.list.size() <= MAX_CACHED_SIZE) {
            this.list.clear();
            SPARE.set(this);
        }
    }
}
