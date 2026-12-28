package com.codingduel.backend.repository;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProblemRepository extends MongoRepository<Problem, String> {

    // Method ke naam se Spring khud query banata hai: { platform: ? } wala koi document hai?
    boolean existsByPlatform(Platform platform);
}
