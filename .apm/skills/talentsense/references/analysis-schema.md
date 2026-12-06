# TalentSense Analysis JSON Schema Reference

Matches `AnalysisBatchResponse.java`, `CandidateAnalysis.java`, and `InterviewQuestion.java`.

## `AnalysisBatchResponse`
| Field | Type | Description |
|---|---|---|
| `message` | `string` | Batch completion status (e.g. `"Analysis completed"`) |
| `excelFile` | `string` | Absolute output path to generated `candidate_analysis_<timestamp>.xlsx` |
| `candidates` | `CandidateAnalysis[]` | Evaluated candidate array |

## `CandidateAnalysis`
| Field | Type | Constraints |
|---|---|---|
| `candidateName` | `string` | Candidate name (falls back to resume filename if blank/`"Unknown"`) |
| `matchScore` | `integer` | `0` to `100` inclusive |
| `matchingSkills` | `string` | Comma-separated matched skills |
| `missingSkills` | `string` | Comma-separated skill gaps |
| `strengths` | `string` | Concise summary of candidate strengths |
| `weaknesses` | `string` | Concise summary of candidate gaps/weaknesses |
| `recommendation` | `string` | Concise recommended next hiring step |
| `finalVerdict` | `string` | `"Strong Fit"` \| `"Moderate Fit"` \| `"Weak Fit"` |
| `interviewQuestions` | `InterviewQuestion[]` | 5 `"Technical"` + 3 `"Behavioral"` items (`question`, `referenceAnswer`) |
