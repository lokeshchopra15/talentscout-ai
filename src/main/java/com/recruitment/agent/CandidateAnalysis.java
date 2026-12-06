package com.recruitment.agent;
import java.util.ArrayList;
import java.util.List;
public class CandidateAnalysis {
    private String candidateName = "Unknown";
    private int matchScore;
    private String matchingSkills = "";
    private String missingSkills = "";
    private String strengths = "";
    private String weaknesses = "";
    private String recommendation = "";
    private String finalVerdict = "";
    private List<InterviewQuestion> interviewQuestions = new ArrayList<>();
    public String getCandidateName(){return candidateName;} public void setCandidateName(String v){candidateName=v;}
    public int getMatchScore(){return matchScore;} public void setMatchScore(int v){matchScore=v;}
    public String getMatchingSkills(){return matchingSkills;} public void setMatchingSkills(String v){matchingSkills=v;}
    public String getMissingSkills(){return missingSkills;} public void setMissingSkills(String v){missingSkills=v;}
    public String getStrengths(){return strengths;} public void setStrengths(String v){strengths=v;}
    public String getWeaknesses(){return weaknesses;} public void setWeaknesses(String v){weaknesses=v;}
    public String getRecommendation(){return recommendation;} public void setRecommendation(String v){recommendation=v;}
    public String getFinalVerdict(){return finalVerdict;} public void setFinalVerdict(String v){finalVerdict=v;}
    public List<InterviewQuestion> getInterviewQuestions(){return interviewQuestions;} public void setInterviewQuestions(List<InterviewQuestion> v){interviewQuestions=v;}
}
