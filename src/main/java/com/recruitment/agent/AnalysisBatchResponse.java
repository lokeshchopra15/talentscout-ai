package com.recruitment.agent;
import java.util.List;
public record AnalysisBatchResponse(String message, String excelFile, List<CandidateAnalysis> candidates) {}
