package com.codingduel.backend.service;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;
import com.codingduel.backend.model.ProblemSync;
import com.codingduel.backend.repository.ProblemRepository;
import com.codingduel.backend.repository.ProblemSyncRepository;
import com.codingduel.backend.source.ProblemSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Sources (Codeforces, ...) se problems laake Mongo mein daalta hai.
 * Problems dhoondhne ka kaam ProblemService ka hai, yahan sirf likhna hota hai.
 */
@Service
public class ProblemSyncService {

    private static final Logger log = LoggerFactory.getLogger(ProblemSyncService.class);

    private final List<ProblemSource> sources;
    private final ProblemRepository problemRepository;
    private final ProblemSyncRepository syncRepository;
    private final Duration maxAge;

    public ProblemSyncService(List<ProblemSource> sources,
                              ProblemRepository problemRepository,
                              ProblemSyncRepository syncRepository,
                              @Value("${problems.sync.max-age}") Duration maxAge) {
        this.sources = sources;
        this.problemRepository = problemRepository;
        this.syncRepository = syncRepository;
        this.maxAge = maxAge;
    }

    /** App start hone pe: sirf tab sync karo jab zaroorat ho. */
    @EventListener(ApplicationReadyEvent.class)
    public void syncOnStartupIfNeeded() {
        for (ProblemSource source : sources) {
            Platform platform = source.platform();
            if (needsSync(platform)) {
                sync(source);
            } else {
                log.info("{} problems are fresh, skipping sync", platform);
            }
        }
    }

    /** Roz ek baar (problems.sync.cron ke time pe) saare sources refresh karo. */
    @Scheduled(cron = "${problems.sync.cron}", zone = "${problems.sync.zone}")
    public void scheduledSync() {
        log.info("Scheduled problem sync started");
        syncAll();
    }

    /** Saare sources ko refresh karo, chahe fresh hon ya nahi. */
    public void syncAll() {
        for (ProblemSource source : sources) {
            sync(source);
        }
    }

    private boolean needsSync(Platform platform) {
        // 1. DB mein is platform ki ek bhi problem nahi hai (pehli baar, ya kisi ne data mita diya)
        if (!problemRepository.existsByPlatform(platform)) {
            return true;
        }
        // 2. Sync ka record hi nahi hai, ya maxAge (24h) se purana hai
        Optional<ProblemSync> lastSync = syncRepository.findById(platform.name());
        if (lastSync.isEmpty()) {
            return true;
        }
        Instant staleAfter = lastSync.get().getLastSyncedAt().plus(maxAge);
        return Instant.now().isAfter(staleAfter);
    }

    private void sync(ProblemSource source) {
        Platform platform = source.platform();
        try {
            List<Problem> fetched = source.fetchAll();
            if (fetched.isEmpty()) {
                // Kuch gadbad lag rahi hai: purana data rehne do, sync record mat badlo
                log.warn("{} returned 0 problems, keeping existing data", platform);
                return;
            }

            // _id humari apni hai (CODEFORCES-4A), isliye saveAll = upsert, duplicates nahi banenge
            problemRepository.saveAll(fetched);
            syncRepository.save(new ProblemSync(platform.name(), Instant.now(), fetched.size()));

            log.info("Synced {} problems from {}", fetched.size(), platform);
        } catch (Exception e) {
            // Ek source fail ho toh baaki ruke nahi, aur DB ka purana data bacha rahe
            log.error("Could not sync problems from {}, keeping existing data", platform, e);
        }
    }
}
