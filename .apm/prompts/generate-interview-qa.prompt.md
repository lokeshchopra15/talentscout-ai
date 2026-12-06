---
name: generate-interview-qa
description: Generate 5 role-specific technical questions and 3 behavioral questions with reference answers grounded in a candidate's resume and target JD.
---

# Generate Grounded Interview Q&A

Given a target **Job Description**, a candidate's **Resume**, and any identified **Missing Skills**, generate **8 structured interview questions**:

1. **5 Technical Questions (`type: "Technical"`):**
   - Probe core skills claimed on the resume that overlap with the JD.
   - Include at least 1–2 targeted questions assessing high-priority missing/adjacent skills.
2. **3 Behavioral Questions (`type: "Behavioral"`):**
   - Assess ownership, debugging/incident response, collaboration, and upskilling agility grounded in the candidate's listed roles.
3. **Reference Answers (`referenceAnswer`):**
   - Provide concise, evaluator-ready answer criteria detailing what strong candidates should cover.
