package com.medivault.util;

import com.medivault.exception.MedicVaultException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class RecentActivityLog<T> {
    private final Deque<T> entries = new ArrayDeque<>();
    private final int capacity;

    public RecentActivityLog(int capacity) {
        if (capacity < 1) {
            throw new MedicVaultException("Activity log capacity must be at least one.");
        }
        this.capacity = capacity;
    }

    public void record(T entry) {
        if (entries.size() == capacity) {
            entries.removeLast();
        }
        entries.addFirst(entry);
    }

    public List<T> entries() {
        return List.copyOf(entries);
    }
}
