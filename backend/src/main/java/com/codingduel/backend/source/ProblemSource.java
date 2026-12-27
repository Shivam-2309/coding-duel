package com.codingduel.backend.source;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;

import java.util.List;

public interface ProblemSource {

    Platform platform();

    List<Problem> fetchAll();
}
