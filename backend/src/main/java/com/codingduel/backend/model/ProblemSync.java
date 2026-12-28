package com.codingduel.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Har platform ka ek document: aakhri baar kab sync hua aur kitni problems aayi.
 * Example: { _id: "CODEFORCES", lastSyncedAt: ..., count: 11244 }
 */
@Document(collection = "problem_sync")
public class ProblemSync {

    @Id
    private final String id;
    private final Instant lastSyncedAt;
    private final int count;

    public ProblemSync(String id, Instant lastSyncedAt, int count) {
        this.id = id;
        this.lastSyncedAt = lastSyncedAt;
        this.count = count;
    }

    public String getId() {
        return id;
    }

    public Instant getLastSyncedAt() {
        return lastSyncedAt;
    }

    public int getCount() {
        return count;
    }
}
