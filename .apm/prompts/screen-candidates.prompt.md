---
name: screen-candidates
description: Compare one Job Description against a candidate resume and output structured TalentSense CandidateAnalysis JSON.
---

# Screen Candidate Against Job Description

Compare the provided **Job Description** and **Resume** and return **ONLY valid JSON** (no markdown fences) matching this schema:

```json
{
  "candidateName": "string",
  "matchScore": 0,
  "matchingSkills": "comma-separated",
  "missingSkills": "comma-separated",
  "strengths": "concise",
  "weaknesses": "concise",
  "recommendation": "concise next action",
  "finalVerdict": "Strong Fit|Moderate Fit|Weak Fit",
  "interviewQuestions": [
    {
      "type": "Technical|Behavioral",
      "question": "string",
      "referenceAnswer": "string"
    }
  ]
}
```

## Rules
- `matchScore` must be an integer from `0` to `100`.
- Create exactly **5 Technical** and **3 Behavioral** questions grounded in both the JD and resume.
- Do not infer protected traits; keep final hiring decisions with the recruiter.
