---
name: talentsense
description: Skill contract and operational workflow for TalentSense AI resume screening, candidate scoring, Q&A generation, and Excel report export.
---

# TalentSense Skill

## Purpose
Standardizes how **TalentSense** evaluates candidate resumes against job descriptions, generates interview preparation content, and validates output schemas before Excel reporting.

## Workflow
1. Extract plain text from uploaded `.pdf`, `.docx`, or `.txt` files (`DocumentTextExtractor`).
2. Evaluate each candidate using the rubric in `assets/evaluation-rubric-template.yaml`.
3. Enforce the strict JSON contract in `references/analysis-schema.md`.
4. Validate output integrity with `scripts/validate_analysis.py` (score bounds `0–100`, valid verdict enum, 5 Technical + 3 Behavioral questions).
5. Export the 12-column `.xlsx` workbook via `RecruitmentService.writeExcel()`.
