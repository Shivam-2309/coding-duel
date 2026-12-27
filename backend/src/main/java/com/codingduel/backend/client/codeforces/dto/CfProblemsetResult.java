package com.codingduel.backend.client.codeforces.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
    public class CfProblemsetResult {
    private List<CfProblem> problems;

    public CfProblemsetResult(){

    }

    public List<CfProblem> getProblems(){
        return problems;
    }

    public void setProblems(List<CfProblem> problems){
        this.problems = problems;
    }
}
