package com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang;

import java.util.Iterator;
import java.util.NoSuchElementException;

public abstract class NonNullIterator<T> implements Iterator<T> {

    protected static final Object NO_MORE_ELEMENTS = new Object();

    private Object next;

    protected NonNullIterator<T> reset() {
        next = null;
        return this;
    }

    @Override
    public final boolean hasNext() {
        if (next == NO_MORE_ELEMENTS) {
            return false;
        }
        if (next == null) {
            next = computeNext();
        }
        return next != NO_MORE_ELEMENTS;
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public final T next() {
        if (hasNext()) {
            T current = (T) next;
            next = null;
            return current;
        } else {
            throw new NoSuchElementException();
        }
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    protected final Object computeNext() {
        T next = findNext();
        return next == null ? NO_MORE_ELEMENTS : next;
    }

    protected abstract T findNext();
}
