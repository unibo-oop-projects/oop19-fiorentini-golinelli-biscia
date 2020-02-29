package it.unibo.biscia.utils;

/**
 * Plain Old Java Object for associating threee different objects.
 *
 * @param <X> First object type
 * @param <Y> Second object type
 * @param <Z> Third object type
 */
public class Triad<X, Y, Z> {
    private X first;
    private Y second;
    private Z third;

    public Triad(final X first, final Y second, final Z third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }

    public final X getFirst() {
        return first;
    }

    public final Y getSecond() {
        return second;
    }

    public final Z getThird() {
        return third;
    }

    @Override
    public final int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((first == null) ? 0 : first.hashCode());
        result = prime * result + ((second == null) ? 0 : second.hashCode());
        result = prime * result + ((third == null) ? 0 : third.hashCode());
        return result;
    }

    @Override
    public final boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Triad other = (Triad) obj;
        if (first == null) {
            if (other.first != null) {
                return false;
            }
        } else if (!first.equals(other.first)) {
            return false;
        }
        if (second == null) {
            if (other.second != null) {
                return false;
            }
        } else if (!second.equals(other.second)) {
            return false;
        }
        if (third == null) {
            if (other.third != null) {
                return false;
            }
        } else if (!third.equals(other.third)) {
            return false;
        }
        return true;
    }

}
