package com.codingduel.backend.service;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;
import com.codingduel.backend.source.ProblemSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

@Service
public class ProblemService {

    private static final Logger log = LoggerFactory.getLogger(ProblemService.class);
    private static final int MAX_LIMIT = 100;

    private final List<ProblemSource> sources;

    private volatile Map<String, Problem> problems = Map.of();

    public ProblemService(List<ProblemSource> sources) {
        this.sources = sources;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadOnStartup() {
        refreshAll();
    }

    public void refreshAll() {
        Map<String, Problem> fresh = new HashMap<>();

        for (ProblemSource source : sources) {
            try {
                // Put everything in my memory
                List<Problem> fetched = source.fetchAll();
                for (Problem p : fetched) {
                    fresh.put(p.getId(), p);
                }
                log.info("Loaded {} problems from {}", fetched.size(), source.platform());
            } catch (Exception e) {
                log.error("Could not load problems from {}, keeping old ones", source.platform(), e);
                for (Problem p : problems.values()) {
                    if (p.getPlatform() == source.platform()) {
                        fresh.put(p.getId(), p);
                    }
                }
            }
        }

        problems = Map.copyOf(fresh);
    }

    public List<Problem> search(Platform platform, Integer minRating, Integer maxRating,
                                String tag, int limit) {
        int safeLimit = Math.clamp(limit, 1, MAX_LIMIT);
        return filter(platform, minRating, maxRating, tag)
                .sorted(Comparator.comparingInt(Problem::getRating).thenComparing(Problem::getId))
                .limit(safeLimit)
                .toList();
    }

    public Optional<Problem> findById(String id) {
        return Optional.ofNullable(problems.get(id));
    }

    public Optional<Problem> random(Platform platform, Integer minRating, Integer maxRating) {
        List<Problem> matching = filter(platform, minRating, maxRating, null).toList();
        if (matching.isEmpty()) {
            return Optional.empty();
        }
        int index = ThreadLocalRandom.current().nextInt(matching.size());
        return Optional.of(matching.get(index));
    }

    private Stream<Problem> filter(Platform platform, Integer minRating, Integer maxRating, String tag) {
        return problems.values().stream()
                .filter(p -> platform == null || p.getPlatform() == platform)
                .filter(p -> minRating == null || p.getRating() >= minRating)
                .filter(p -> maxRating == null || p.getRating() <= maxRating)
                .filter(p -> tag == null || p.getTags().contains(tag));
    }
}
