package com.recruitment.agent;
import java.util.List;
public class RankingRequest {
    private String jobDescription;
    private List<Candidate> candidates;
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public List<Candidate> getCandidates() { return candidates; }
    public void setCandidates(List<Candidate> candidates) { this.candidates = candidates; }
}
