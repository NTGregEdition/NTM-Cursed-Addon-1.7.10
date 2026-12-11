package com.ntmcursed.llib.group;

import com.ntmcursed.llib.LLibRsc.LeafiaVoid;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;

import java.util.*;
import java.util.function.UnaryOperator;

/**
 * A precise Set that also allows concurrent modifications during iteration and uses {@code .equals()}.
 *
 * @param <E> the type of elements maintained by this set
 */
public class LeafiaSet<E> extends AbstractSet<E> implements Set<E>, List<E>, Cloneable {
	static final LeafiaVoid VOID = new LeafiaVoid();
	transient int quickAccessIndex = 0;
	transient int[] quickAccess;
	transient int[] quickAccessSorted;
	public transient final int quickAccessSize;
	transient int skipStart;

	static Object[] emptyArray = new Object[]{};
	transient Object[] contents;

	public LeafiaSet(int shortcutBits) {
		this.quickAccessSize = 1 << shortcutBits;
		this.init();
	}

	public LeafiaSet() {
		this.quickAccessSize = 8;
		this.init();
	}

	private void init() {
		contents = emptyArray;
		quickAccess = new int[quickAccessSize];
		quickAccessSorted = new int[quickAccessSize];
		Arrays.fill(quickAccess, -1);
		this.skipStart = quickAccessSize;
	}

	public void reflect(LeafiaSet<E> set) {
		if (this.quickAccessSize != set.quickAccessSize)
			throw new LeafiaDevFlaw("Cannot reflect LeafiaSet with different quickAccessSize");
		quickAccess = new int[set.quickAccess.length];
		quickAccessSorted = new int[set.quickAccessSorted.length];
		skipStart = set.skipStart;
		quickAccessIndex = set.quickAccessIndex;
		contents = new Object[set.contents.length];
		System.arraycopy(set.quickAccess, 0, quickAccess, 0, set.quickAccess.length);
		System.arraycopy(set.quickAccessSorted, 0, quickAccessSorted, 0, set.quickAccessSorted.length);
		System.arraycopy(set.contents, 0, contents, 0, set.contents.length);
	}

	boolean isEquals(Object a, Object b) {
		if (a instanceof LeafiaVoid) return false;
		if (b instanceof LeafiaVoid) return false;
		if (a == null || b == null) {
			return (a == null) && (b == null);
		} else {
			return a.equals(b);
		}
	}

	boolean isEqualsInd(int a, int b) {
		if (Math.min(a, b) < 0) return false;
		return isEquals(contents[a], contents[b]);
	}

	void sortQuickAccess() {
		System.arraycopy(quickAccess, 0, quickAccessSorted, 0, quickAccessSize);
		Arrays.sort(quickAccessSorted);
		for (int i = 0; i < quickAccessSize; i++) {
			skipStart = i;
			if (quickAccessSorted[i] >= 0) break;
		}
	}

	void moveQuickAccess(int from, int to) {
		int amt = to - from;
		for (int i = 0; i < quickAccessSize; i++) {
			if (quickAccess[i] >= from)
				quickAccess[i] += amt;
		}
	}

	void addQuickAccess(int element) {
		int sizeSub = quickAccessSize - 1;
		int nextIndex = (quickAccessIndex + 1) & sizeSub;
		for (int i = quickAccessIndex; i > quickAccessIndex - quickAccessSize; i--) {
			if (isEqualsInd(quickAccess[i & sizeSub], element)) {
				if ((i & sizeSub) == quickAccessIndex) return;
				if ((i & sizeSub) == nextIndex) break;
				quickAccess[i & sizeSub] = quickAccess[nextIndex];
				break;
			}
		}
		quickAccess[nextIndex] = element;
		quickAccessIndex = nextIndex;
		sortQuickAccess();
	}

	void removeQuickAccess(int element) {
		int sizeSub = quickAccessSize - 1;
		int nextIndex = (quickAccessIndex + 1) & sizeSub;
		for (int i = quickAccessIndex; i > quickAccessIndex - quickAccessSize; i--) {
			if (isEqualsInd(quickAccess[i & sizeSub], element)) {
				quickAccess[i & sizeSub] = quickAccess[nextIndex];
				quickAccess[nextIndex] = -1;
				sortQuickAccess();
				return;
			}
		}
	}

	int quickSearch(Object element) {
		int sizeSub = quickAccessSize - 1;
		int nextIndex = (quickAccessIndex + 1) & sizeSub;
		for (int i = 0; i < quickAccessSize; i++) {
			int item = quickAccess[(quickAccessIndex - i) & sizeSub];
			if (item >= 0) {
				if (item >= contents.length) continue;
				if (isEquals(contents[item], element)) {
					quickAccess[(quickAccessIndex - i) & sizeSub] = quickAccess[nextIndex];
					quickAccess[nextIndex] = item;
					quickAccessIndex = nextIndex;
					return item;
				}
			}
		}
		return -1;
	}

	@Override
	public Iterator<E> iterator() {
		final Object[] copy = new Object[LeafiaSet.this.contents.length];
		System.arraycopy(contents, 0, copy, 0, contents.length);
		return new Iterator<E>() {
			int needle = 0;

			@Override
			public boolean hasNext() {
				return copy.length > needle;
			}

			@Override
			@SuppressWarnings("unchecked")
			public E next() {
				return (E) (copy[needle++]);
			}
		};
	}

	@Override
	public int size() {
		return this.contents.length;
	}

	@Override
	public boolean isEmpty() {
		return super.isEmpty();
	}

	@Override
	public boolean contains(Object o) {
		return indexOf(o) >= 0;
	}

	@Override
	public int indexOf(Object element) {
		int quick = quickSearch(element);
		if (quick >= 0) return quick;
		int skip = skipStart;
		for (int i = 0; i < contents.length; i++) {
			if (skip < quickAccessSize) {
				if (quickAccessSorted[skip] == i) {
					skip++;
					continue;
				}
			}
			if (isEquals(element, contents[i])) {
				addQuickAccess(i);
				return i;
			}
		}
		return -1;
	}

	@Override
	public int lastIndexOf(Object o) {
		return indexOf(o);
	}

	@Override
	public ListIterator<E> listIterator() {
		throw new UnsupportedOperationException("LeafiaSet does not support listIterator, go home!");
	}

	@Override
	public ListIterator<E> listIterator(int index) {
		throw new UnsupportedOperationException("LeafiaSet does not support listIterator, go home!");
	}

	@Override
	public List<E> subList(int fromIndex, int toIndex) {
		throw new UnsupportedOperationException("W.I.P.");
	}

	@Override
	public Object[] toArray() {
		Object[] readOnlyArray = new Object[contents.length];
		System.arraycopy(contents, 0, readOnlyArray, 0, contents.length);
		return readOnlyArray;
	}

	@Override
	public <T> T[] toArray(T[] a) {
		return super.toArray(a);
	}

	@Override
	public boolean add(E e) {
		if (contains(e)) return false;
		contents = Arrays.copyOf(contents, contents.length + 1);
		contents[contents.length - 1] = e;
		return true;
	}

	public int addAnyway(E e) {
		int index = indexOf(e);
		if (index >= 0) {
			contents[index] = e;
		} else {
			add(e);
		}
		return index;
	}

	public boolean removeElement(Object o) {
		int index = indexOf(o);
		if (index < 0) return false;
		remove(index);
		return true;
	}

	@Override
	public boolean remove(Object o) {
		return removeElement(o);
	}

	@Override
	@SuppressWarnings("unchecked")
	public E remove(int index) {
		E removed = (E) contents[index];
		Object[] transform = new Object[contents.length - 1];
		if (index > 0)
			System.arraycopy(contents, 0, transform, 0, index);
		if (index < contents.length - 1)
			System.arraycopy(contents, index + 1, transform, index, contents.length - index - 1);
		removeQuickAccess(index);
		moveQuickAccess(index + 1, index);
		sortQuickAccess();
		contents = transform;
		return removed;
	}

	@Override
	public boolean containsAll(Collection<?> c) {
		return super.containsAll(c);
	}

	@Override
	public boolean addAll(Collection<? extends E> c) {
		return super.addAll(c);
	}

	@Override
	public boolean addAll(int index, Collection<? extends E> c) {
		boolean allSuccess = true;
		index = Math.max(Math.min(index, this.contents.length - 1), 0);
		for (E e : c) {
			if (!contains(e)) {
				add(index, e);
				index++;
			} else {
				allSuccess = false;
			}
		}
		return allSuccess;
	}

	public boolean addAllAnyway(int index, Collection<? extends E> c) {
		boolean allSuccess = true;
		index = Math.max(Math.min(index, this.contents.length - 1), 0);
		for (E e : c) {
			if (!contains(e)) {
				add(index, e);
				index++;
			} else {
				addAnyway(e);
				allSuccess = false;
			}
		}
		return allSuccess;
	}

	@Override
	public boolean retainAll(Collection<?> c) {
		return super.retainAll(c);
	}

	@Override
	public void replaceAll(UnaryOperator<E> operator) {
		List.super.replaceAll(operator);
	}

	@Override
	public void sort(Comparator<? super E> c) {
		Arrays.fill(quickAccess, -1);
		skipStart = quickAccessSize;
		throw new UnsupportedOperationException("W.I.P.");
	}

	@Override
	public void clear() {
		contents = emptyArray;
		Arrays.fill(quickAccess, -1);
		skipStart = quickAccessSize;
	}

	@Override
	public Spliterator<E> spliterator() {
		return super.spliterator();
	}

	@Override
	@SuppressWarnings("unchecked")
	public E get(int index) {
		return (E) contents[index];
	}

	@Override
	public E set(int index, E newElement) {
		if (contains(newElement))
			return newElement;
		E previous = get(index);
		removeQuickAccess(index);
		sortQuickAccess();
		contents[index] = newElement;
		return previous;
	}

	@Override
	public void add(int index, E element) {
		if (contains(element)) return;
		Object[] transform = new Object[contents.length + 1];
		if (index > 0)
			System.arraycopy(contents, 0, transform, 0, index);
		if (index < contents.length)
			System.arraycopy(contents, index, transform, index + 1, contents.length - index);
		moveQuickAccess(index, index + 1);
		transform[index] = element;
		contents = transform;
	}

	@Override
	public String toString() {
		return super.toString();
	}

	@Override
	public LeafiaSet<E> clone() {
		LeafiaSet<E> copy = new LeafiaSet<>(Integer.numberOfTrailingZeros(quickAccessSize));
		copy.reflect(this);
		return copy;
	}
}
