package com.codingduel.backend.client.codeforces;

import com.codingduel.backend.client.codeforces.dto.CfProblem;
import com.codingduel.backend.client.codeforces.dto.CfResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class CodeforcesClient {

    private final RestClient restClient;

    public CodeforcesClient(@Value("${codeforces.base-url}") String baseUrl,
                            @Value("${codeforces.connect-timeout}") Duration connectTimeout,
                            @Value("${codeforces.read-timeout}") Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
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
