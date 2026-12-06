#!/usr/bin/env python3
"""Schema validator for TalentSense CandidateAnalysis and AnalysisBatchResponse JSON."""

from __future__ import annotations

import json
import pathlib
import sys

VALID_VERDICTS = {"Strong Fit", "Moderate Fit", "Weak Fit"}


def validate_candidate(candidate: dict, idx: int) -> list[str]:
    errors: list[str] = []
    prefix = f"candidates[{idx}]"

    score = candidate.get("matchScore")
    if not isinstance(score, int) or not (0 <= score <= 100):
        errors.append(f"{prefix}.matchScore must be an integer between 0 and 100")

    verdict = candidate.get("finalVerdict")
    if verdict not in VALID_VERDICTS:
        errors.append(f"{prefix}.finalVerdict must be one of {sorted(VALID_VERDICTS)}, got {verdict!r}")

    for field in ("candidateName", "matchingSkills", "missingSkills", "strengths", "weaknesses", "recommendation"):
        if not isinstance(candidate.get(field), str):
            errors.append(f"{prefix}.{field} must be a string")

    questions = candidate.get("interviewQuestions")
    if not isinstance(questions, list):
        errors.append(f"{prefix}.interviewQuestions must be a list")
        return errors

    tech_count = sum(1 for q in questions if str(q.get("type", "")).lower() == "technical")
    beh_count = sum(1 for q in questions if str(q.get("type", "")).lower() == "behavioral")
    if tech_count != 5 or beh_count != 3:
        errors.append(f"{prefix}.interviewQuestions should contain 5 Technical and 3 Behavioral (got {tech_count}T/{beh_count}B)")

    for q_idx, q in enumerate(questions):
        if not str(q.get("question", "")).strip():
            errors.append(f"{prefix}.interviewQuestions[{q_idx}].question cannot be empty")
        if not str(q.get("referenceAnswer", "")).strip():
            errors.append(f"{prefix}.interviewQuestions[{q_idx}].referenceAnswer cannot be empty")

    return errors


def validate_payload(payload: dict) -> list[str]:
    if "candidates" in payload and isinstance(payload["candidates"], list):
        candidates = payload["candidates"]
    else:
        candidates = [payload]

    errors: list[str] = []
    for idx, candidate in enumerate(candidates):
        errors.extend(validate_candidate(candidate, idx))
    return errors


def main() -> int:
    if len(sys.argv) != 2:
        print("Usage: python validate_analysis.py <path-to-analysis.json>", file=sys.stderr)
        return 2

    json_path = pathlib.Path(sys.argv[1])
    payload = json.loads(json_path.read_text(encoding="utf-8"))
    errors = validate_payload(payload)
    if errors:
        for err in errors:
            print(f"[INVALID] {err}", file=sys.stderr)
        return 1

    print("[OK] TalentSense analysis JSON is valid.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
