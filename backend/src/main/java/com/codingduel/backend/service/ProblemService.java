package com.codingduel.backend.service;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;
import com.codingduel.backend.repository.ProblemRepository;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Mongo se problems dhoondhta hai. Mongo mein daalne ka kaam ProblemSyncService ka hai.
 */
@Service
public class ProblemService {

    private static final int MAX_LIMIT = 100;

    private final ProblemRepository problemRepository;
    private final MongoTemplate mongoTemplate;

    public ProblemService(ProblemRepository problemRepository, MongoTemplate mongoTemplate) {
        this.problemRepository = problemRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Problem> search(Platform platform, Integer minRating, Integer maxRating,
                                String tag, int limit) {
        int safeLimit = Math.clamp(limit, 1, MAX_LIMIT);

        Query query = new Query(filter(platform, minRating, maxRating, tag))
                .with(Sort.by("rating").and(Sort.by("id")))
                .limit(safeLimit);

        return mongoTemplate.find(query, Problem.class);
    }

    public Optional<Problem> findById(String id) {
        return problemRepository.findById(id);
    }

    public Optional<Problem> random(Platform platform, Integer minRating, Integer maxRating) {
        // Mongo khud filter karke ek random document deta hai ($match → $sample)
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(filter(platform, minRating, maxRating, null)),
                Aggregation.sample(1));

        Problem problem = mongoTemplate
                .aggregate(aggregation, Problem.class, Problem.class)
                .getUniqueMappedResult();
        return Optional.ofNullable(problem);
    }

    /** Jo filter null nahi hai, sirf wahi query mein jaata hai. */
    private Criteria filter(Platform platform, Integer minRating, Integer maxRating, String tag) {
        Criteria criteria = new Criteria();

        if (platform != null) {
            criteria = criteria.and("platform").is(platform);
        }
        if (minRating != null || maxRating != null) {
            Criteria rating = criteria.and("rating");
            if (minRating != null) {
                rating.gte(minRating);
            }
            if (maxRating != null) {
                rating.lte(maxRating);
            }
            criteria = rating;
        }
        if (tag != null) {
            // tags ek array hai; { tags: "dp" } matlab array mein "dp" ho
            criteria = criteria.and("tags").is(tag);
        }
        return criteria;
    }
}
