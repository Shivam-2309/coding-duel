package com.codingduel.backend.client.codeforces.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CfResponse {
    private String status;
    private String comment;
    private CfProblemsetResult result;

    public CfResponse(){
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public CfProblemsetResult getResult() {
        return result;
    }

    public void setResult(CfProblemsetResult result) {
        this.result = result;
    }
}
