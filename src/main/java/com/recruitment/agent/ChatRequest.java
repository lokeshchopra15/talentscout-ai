package com.recruitment.agent;

import java.util.List;

public record ChatRequest(
        String message,
        List<ChatTurn> history,
        List<CandidateAnalysis> candidates,
        String clientTime
) {
    public record ChatTurn(String role, String content) {}
}
