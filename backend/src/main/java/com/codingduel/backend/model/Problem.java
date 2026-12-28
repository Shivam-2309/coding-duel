package com.codingduel.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "problems")
@CompoundIndex(name = "platform_rating", def = "{'platform': 1, 'rating': 1}")
public class Problem {

    @Id
    private final String id;
    private final Platform platform;
    private final String externalId;
    private final String name;
    private final int rating;
    private final List<String> tags;
    private final String url;

    public Problem(String id, Platform platform, String externalId, String name,
                   int rating, List<String> tags, String url) {
        this.id = id;
        this.platform = platform;
        this.externalId = externalId;
        this.name = name;
        this.rating = rating;
        this.tags = tags;
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public Platform getPlatform() {
        return platform;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getName() {
        return name;
    }

    public int getRating() {
        return rating;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getUrl() {
        return url;
    }
}
