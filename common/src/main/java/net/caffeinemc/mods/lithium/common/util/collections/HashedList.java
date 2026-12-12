package net.caffeinemc.mods.lithium.common.util.collections;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

/**
 * Wraps a {@link List} and keeps a hash table for O(1) lookups by mapped key.
 */
@SuppressWarnings("SuspiciousMethodCalls")
public class HashedList<T, U> implements List<T> {
    private final ObjectArrayList<T> list;
    private final Function<T, U> keyFunction;
    private final Object2IntOpenHashMap<U> keyCounts;

    /**
     * @param list        initial elements
     * @param keyFunction must preserve equality a.equals(b) => (f(a)).equals(f(b))
     */
    public HashedList(Collection<T> list, Function<T, U> keyFunction) {
        this.list = new ObjectArrayList<>();
        this.list.addAll(list);

        this.keyFunction = keyFunction;
        this.keyCounts = new Object2IntOpenHashMap<>();
        this.keyCounts.defaultReturnValue(0);

        for (T obj : this.list) {
            this.keyCounts.addTo(this.keyFunction.apply(obj), 1);
        }
    }

    public <E> boolean containsMappedKey(E value) {
        return this.keyCounts.containsKey(value);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return this.list.contains(o);
    }

    @Override
    public Iterator<T> iterator() {
        return this.listIterator();
    }

    @Override
    public Object[] toArray() {
        return this.list.toArray();
    }

    @Override
    public <T1> T1[] toArray(T1 @NotNull [] a) {
        return this.list.toArray(a);
    }

    @Override
    public boolean add(T t) {
        this.trackObjectAdded(t);

        return this.list.add(t);
    }

    @Override
    public boolean remove(Object o) {
        boolean remove = this.list.remove(o);
        if (remove) {
            this.trackObjectRemoved(o);
        }
        return remove;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return this.list.containsAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        for (T obj : c) {
            this.trackObjectAdded(obj);
        }

        //Hoping this never throws
        return this.list.addAll(c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends T> c) {
        if (index < 0 || index > size()) {
            throw new IndexOutOfBoundsException(index);
        }
        for (T obj : c) {
            this.trackObjectAdded(obj);
        }
        //Hoping this never throws
        return this.list.addAll(index, c);
    }

    @Override
    public boolean removeAll(@NotNull Collection<?> c) {
        if (c == this) {
            boolean wasEmpty = this.isEmpty();
            this.clear();
            return !wasEmpty;
        }
        if (this.size() >= 4 && c.size() > 4 && c instanceof List) {
            c = new ObjectOpenHashSet<>(c);
        }
        try {
            return this.list.removeAll(c);
        } finally {
            this.rebuildKeyCounts();
        }
    }

    @Override
    public boolean retainAll(@NotNull Collection<?> c) {
        if (c == this) {
            return false;
        }
        if (this.size() >= 4 && c.size() > 4 && c instanceof List) {
            c = new ObjectOpenHashSet<>(c);
        }
        try {
            return this.list.retainAll(c);
        } finally {
            this.rebuildKeyCounts();
        }
    }

    @Override
    public void clear() {
        this.keyCounts.clear();
        this.list.clear();
    }

    @Override
    public T get(int index) {
        return this.list.get(index);
    }

    @Override
    public T set(int index, T element) {
        T prev = this.list.set(index, element);

        if (!Objects.equals(prev, element)) {
            this.trackObjectRemoved(prev);
            this.trackObjectAdded(element);
        }

        return prev;
    }

    @Override
    public void add(int index, T element) {
        this.list.add(index, element);
        this.trackObjectAdded(element);
    }

    @Override
    public T remove(int index) {
        T prev = this.list.remove(index);

        this.trackObjectRemoved(prev);

        return prev;
    }

    @Override
    public int indexOf(Object o) {
        return this.list.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return this.list.lastIndexOf(o);
    }

    @Override
    public ListIterator<T> listIterator() {
        return this.listIterator(0);
    }

    @Override
    public ListIterator<T> listIterator(int index) {
        return new ListIterator<>() {
            private final ListIterator<T> inner = HashedList.this.list.listIterator(index);
            private T lastReturned;

            @Override
            public boolean hasNext() {
                return this.inner.hasNext();
            }

            @Override
            public T next() {
                return this.lastReturned = this.inner.next();
            }

            @Override
            public boolean hasPrevious() {
                return this.inner.hasPrevious();
            }

            @Override
            public T previous() {
                return this.lastReturned = this.inner.previous();
            }

            @Override
            public int nextIndex() {
                return this.inner.nextIndex();
            }

            @Override
            public int previousIndex() {
                return this.inner.previousIndex();
            }

            @Override
            public void remove() {
                this.inner.remove();
                HashedList.this.trackObjectRemoved(this.lastReturned);
                this.lastReturned = null;
            }

            @Override
            public void set(T t) {
                T prev = this.lastReturned;
                this.inner.set(t);
                if (prev != t) {
                    HashedList.this.trackObjectRemoved(prev);
                    HashedList.this.trackObjectAdded(t);
                }
                this.lastReturned = t;
            }

            @Override
            public void add(T t) {
                this.inner.add(t);
                HashedList.this.trackObjectAdded(t);
                this.lastReturned = null;
            }
        };
    }

    @Override
    public List<T> subList(int fromIndex, int toIndex) {
        List<T> subList = this.list.subList(fromIndex, toIndex);
        return new AbstractList<>() {
            @Override
            public T get(int index) {
                return subList.get(index);
            }

            @Override
            public int size() {
                return subList.size();
            }

            @Override
            public T set(int index, T element) {
                T previous = subList.set(index, element);
                if (previous != element) {
                    HashedList.this.trackObjectRemoved(previous);
                    HashedList.this.trackObjectAdded(element);
                }
                return previous;
            }

            @Override
            public void add(int index, T element) {
                subList.add(index, element);
                HashedList.this.trackObjectAdded(element);
            }

            @Override
            public T remove(int index) {
                T removed = subList.remove(index);
                HashedList.this.trackObjectRemoved(removed);
                return removed;
            }
        };
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof HashedList<?, ?> hl ? this.list.equals(hl.list) : this.list.equals(obj);
    }

    @Override
    public int hashCode() {
        return this.list.hashCode();
    }

    private void trackObjectAdded(T t) {
        this.keyCounts.addTo(this.keyFunction.apply(t), 1);
    }

    private void rebuildKeyCounts() {
        this.keyCounts.clear();
        for (T obj : this.list) {
            this.keyCounts.addTo(this.keyFunction.apply(obj), 1);
        }
    }

    @SuppressWarnings("unchecked")
    private void trackObjectRemoved(Object o) {
        U key = this.keyFunction.apply((T) o);
        if (this.keyCounts.addTo(key, -1) <= 1) {
            this.keyCounts.removeInt(key);
        }
    }
}
