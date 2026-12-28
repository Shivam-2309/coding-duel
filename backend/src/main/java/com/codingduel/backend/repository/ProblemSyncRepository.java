package com.codingduel.backend.repository;

import com.codingduel.backend.model.ProblemSync;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProblemSyncRepository extends MongoRepository<ProblemSync, String> {
}
