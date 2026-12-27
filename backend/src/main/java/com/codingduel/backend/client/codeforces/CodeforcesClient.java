package com.codingduel.backend.client.codeforces;

import com.codingduel.backend.client.codeforces.dto.CfProblem;
import com.codingduel.backend.client.codeforces.dto.CfResponse;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class CodeforcesClient {

    private static final String BASE_URL = "https://codeforces.com/api";

    private final RestClient restClient;

    public CodeforcesClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(30));

        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .requestFactory(factory)
                .build();
    }

    public List<CfProblem> fetchAllProblems() {
        CfResponse response = restClient.get()
                .uri("/problemset.problems")
                .retrieve()
                .body(CfResponse.class);

        if (response == null || !"OK".equals(response.getStatus())) {
            String reason = (response == null) ? "empty response" : response.getComment();
            throw new IllegalStateException("Codeforces API failed: " + reason);
        }

        return response.getResult().getProblems();
    }
}
