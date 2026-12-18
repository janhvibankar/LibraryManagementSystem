package com.library.gui.components;

import java.util.Objects;

/**
 * Represents a dropdown item pairing a database ID with a display label,
 * avoiding key collisions when multiple records share the same display name.
 */
public final class ComboItem {

    private final int id;
    private final String label;

    public ComboItem(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComboItem)) return false;
        ComboItem other = (ComboItem) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
