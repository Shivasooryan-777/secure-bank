package com.securebank.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Composite key for TreeMap-backed transaction history.
 * Uses a monotonic sequence as a tie-breaker so transactions occurring
 * in the exact same millisecond never overwrite each other.
 */
public class TransactionKey implements Comparable<TransactionKey> {
    private final LocalDateTime timestamp;
    private final long sequence;

    public TransactionKey(LocalDateTime timestamp, long sequence) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null");
        this.sequence = sequence;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public long getSequence() {
        return sequence;
    }

    @Override
    public int compareTo(TransactionKey other) {
        int timeCmp = this.timestamp.compareTo(other.timestamp);
        if (timeCmp != 0) {
            return timeCmp;
        }
        return Long.compare(this.sequence, other.sequence);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TransactionKey that)) return false;
        return sequence == that.sequence && timestamp.equals(that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp, sequence);
    }
}
