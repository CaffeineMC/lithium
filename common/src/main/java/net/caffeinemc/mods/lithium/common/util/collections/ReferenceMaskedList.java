package net.caffeinemc.mods.lithium.common.util.collections;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;

import java.util.*;
import java.util.function.Consumer;

public class ReferenceMaskedList<E> extends AbstractList<E> {
    private final ReferenceArrayList<E> allElements;
    private final BitSet visibleMask;
    private final Reference2IntOpenHashMap<E> element2Index;
    private final boolean defaultVisibility;
    private int numCleared;

    public ReferenceMaskedList(ReferenceArrayList<E> allElements, boolean defaultVisibility) {
        this.allElements = new ReferenceArrayList<>();
        this.visibleMask = new BitSet();
        this.defaultVisibility = defaultVisibility;
        this.element2Index = new Reference2IntOpenHashMap<>();
        this.element2Index.defaultReturnValue(-1);

        this.addAll(allElements);
    }

    public ReferenceMaskedList() {
        this(new ReferenceArrayList<>(), true);
    }

    public int totalSize() {
        return this.allElements.size();
    }


    public void addOrSet(E element, boolean visible) {
        int index = this.element2Index.getInt(element);
        if (index != -1) {
            this.visibleMask.set(index, visible);
        } else {
            this.add(element);
            this.setVisible(element, visible);
        }
    }

    public void setVisible(E element, final boolean visible) {
        int index = this.element2Index.getInt(element);
        if (index != -1) {
            this.visibleMask.set(index, visible);
        }
        //ignore when the element is not in the collection
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            int nextIndex = 0;
            int cachedNext = -1;

            @Override
            public boolean hasNext() {
                return (this.cachedNext = ReferenceMaskedList.this.visibleMask.nextSetBit(this.nextIndex)) != -1;
            }

            @Override
            public E next() {
                int index = this.cachedNext;
                if (index == -1) {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        index = this.cachedNext;
                    }
                }
                this.cachedNext = -1;
                this.nextIndex = index + 1;
                return ReferenceMaskedList.this.allElements.get(index);
            }
        };
    }

    @Override
    public Spliterator<E> spliterator() {
        return new Spliterators.AbstractSpliterator<E>(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.NONNULL) {
            int nextIndex = 0;

            @Override
            public boolean tryAdvance(Consumer<? super E> action) {
                int index = ReferenceMaskedList.this.visibleMask.nextSetBit(this.nextIndex);
                if (index == -1) {
                    return false;
                }
                this.nextIndex = index + 1;
                action.accept(ReferenceMaskedList.this.allElements.get(index));
                return true;
            }
        };
    }

    @Override
    public boolean add(E e) {
        Objects.requireNonNull(e, "ReferenceMaskedList does not support null elements");
        int index = this.allElements.size();
        int oldIndex = this.element2Index.putIfAbsent(e, index);
        if (oldIndex != -1) {
            throw new IllegalStateException("MaskedList must not contain duplicates! Trying to add " + e + " but it is already present at index " + oldIndex + ". Current size: " + this.allElements.size());
        }
        this.allElements.add(e);
        this.visibleMask.set(index, this.defaultVisibility);
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = this.element2Index.removeInt(o);
        if (index == -1) {
            return false;
        }
        this.visibleMask.clear(index);
        this.allElements.set(index, null);
        this.numCleared++;


        if (this.numCleared * 2 > this.allElements.size()) {
            ReferenceArrayList<E> clonedElements = this.allElements.clone();
            BitSet clonedVisibleMask = (BitSet) this.visibleMask.clone();
            this.allElements.clear();
            this.visibleMask.clear();
            this.element2Index.clear();
            for (int i = 0; i < clonedElements.size(); i++) {
                E element = clonedElements.get(i);
                if (element == null) {
                    continue;
                }
                int newIndex = this.allElements.size();
                this.allElements.add(element);
                this.visibleMask.set(newIndex, clonedVisibleMask.get(i));
                this.element2Index.put(element, newIndex);
            }
            this.numCleared = 0;
        }
        return true;
    }

    @Override
    public E get(int index) {
        if (index < 0 || index >= this.size()) {
            throw new IndexOutOfBoundsException(index);
        }

        int i = -1;
        for (int visibleIndex = 0; visibleIndex <= index; visibleIndex++) {
            i = this.visibleMask.nextSetBit(i + 1);
        }
        return this.allElements.get(i);
    }

    @Override
    public int size() {
        return this.visibleMask.cardinality();
    }
}
