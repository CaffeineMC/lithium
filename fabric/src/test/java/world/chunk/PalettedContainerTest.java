package world.chunk;

import net.minecraft.core.IdMap;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.Test;
import util.TestBootstrap;

import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PalettedContainerTest extends TestBootstrap {
    @Test
    void packingFromARegistryLookupDoesNotOverwriteTheOuterIndices() {
        var ids = new NestedIds();
        var strategy = Strategy.createForNoiseBiomes(ids);
        // Four bits selects the global palette. Looking up c happens after the index of b was written.
        var outer = new PalettedContainer<>("a", strategy, 4);
        outer.set(1, 0, 0, "b");
        outer.set(2, 0, 0, "c");
        var inner = new PalettedContainer<>("a", strategy, 4);
        inner.set(0, 0, 0, "b");
        inner.set(1, 0, 0, "b");
        ids.onLookup = () -> inner.pack(strategy);

        var packed = outer.pack(strategy);
        assertNull(ids.onLookup);
        var restored = PalettedContainer.unpack(strategy, packed).getOrThrow();
        assertEquals("b", restored.get(1, 0, 0));
        assertEquals("c", restored.get(2, 0, 0));
        assertEquals("a", restored.get(3, 0, 0));
    }

    private static final class NestedIds implements IdMap<String> {
        private final List<String> entries = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i");
        private Runnable onLookup;

        @Override
        public int getId(String value) {
            return this.entries.indexOf(value);
        }

        @Override
        public String byId(int id) {
            if (id == 2 && this.onLookup != null) {
                Runnable nested = this.onLookup;
                this.onLookup = null;
                nested.run();
            }
            return id >= 0 && id < this.entries.size() ? this.entries.get(id) : null;
        }

        @Override
        public int size() {
            return this.entries.size();
        }

        @Override
        public Iterator<String> iterator() {
            return this.entries.iterator();
        }
    }
}
