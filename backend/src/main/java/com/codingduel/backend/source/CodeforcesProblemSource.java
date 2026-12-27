package com.codingduel.backend.source;

import com.codingduel.backend.client.codeforces.CodeforcesClient;
import com.codingduel.backend.client.codeforces.dto.CfProblem;
import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CodeforcesProblemSource implements ProblemSource {

    private static final String PROBLEM_URL = "https://codeforces.com/problemset/problem/";

    private final CodeforcesClient client;
    public CodeforcesProblemSource(CodeforcesClient client) {
        this.client = client;
    }

    @Override
    public Platform platform() {
        return Platform.CODEFORCES;
    }

    @Override
    public List<Problem> fetchAll() {
        return client.fetchAllProblems().stream()
                .filter(this::isUsable)
                .map(this::toProblem)
                .toList();
    }

    private boolean isUsable(CfProblem p) {
        return p.getContestId() != null
                && p.getIndex() != null
                && p.getRating() != null
                && "PROGRAMMING".equals(p.getType());
    }

    private Problem toProblem(CfProblem p) {
        String externalId = p.getContestId() + p.getIndex();
        String id = Platform.CODEFORCES.name() + "-" + externalId;
        String url = PROBLEM_URL + p.getContestId() + "/" + p.getIndex();
        List<String> tags = (p.getTags() == null) ? List.of() : p.getTags();

        return new Problem(id, Platform.CODEFORCES, externalId, p.getName(),
                p.getRating(), tags, url);
    }
}
