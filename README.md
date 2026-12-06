# TalentSense

TalentSense turns a job description and a batch of candidate resumes into **structured candidate match evaluations, grounded interview Q&A prep, and a formatted Excel report**, complete with match scoring (`0–100`), matching vs. missing skill breakdowns, strengths/weaknesses, hiring recommendations, and interactive Q&A practice controls. Every analysis runs **stateless with zero database and no login required**, powered by **Spring Boot 3.3.5 (Java 17)**, **LangChain4j**, **Apache PDFBox & POI**, and a pure **HTML5 + external CSS3** glassmorphic UI.

<details>
<summary><strong>Table of Contents</strong></summary>

- [Key Benefits](#key-benefits)
- [Artifact Overview](#artifact-overview)
- [How It Works](#how-it-works)
- [Why This Project Exists](#why-this-project-exists)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Installation and Local Setup](#installation-and-local-setup)
  - [API Endpoints and Architecture](#api-endpoints-and-architecture)
- [Usage](#usage)
  - [Inputs, Parameters and Outputs](#inputs-parameters-and-outputs)
  - [Example Output](#example-output)
  - [Exporting and Reviewing Excel Reports](#exporting-and-reviewing-excel-reports)
- [Results and Demo Evidence](#results-and-demo-evidence)
- [Compatibility](#compatibility)
- [Safety, Privacy and Limitations](#safety-privacy-and-limitations)
- [Repository Structure](#repository-structure)
- [Project Metadata](#project-metadata)
- [Development, Contributing and Feedback](#development-contributing-and-feedback)

</details>

---

## Key Benefits

Comparison between screening resumes manually across multiple documents and using **TalentSense**:

| Measure | Manual Resume Screening | TalentSense | Advantage |
|---|---|---|---|
| JD vs. multiple resume comparison | Opening PDFs/DOCX files one by one | Batch drag-and-drop upload (`PDF`, `DOCX`, `TXT`) | **All-in-one screening** |
| Scoring, skill gaps & fit verdicts | Subjective notes across spreadsheets | Structured `0–100` match score, skill chips & verdict | **Consistent evaluation** |
| Interview preparation | Writing technical & behavioral questions manually | 5 Technical + 3 Behavioral Q&A with reference answers | **Role-grounded prep** |
| Reporting & data privacy | Manual copy-paste into Excel | Auto-generated 12-column `.xlsx` workbook, zero DB | **Instant & stateless** |

- **Faster candidate shortlisting:** compares one job description against one or multiple resumes in a single batch and ranks candidates with visual SVG score rings.
- **Grounded interview Q&A:** generates 5 technical and 3 behavioral questions per candidate—each paired with a reference answer tied directly to the uploaded JD and resume.
- **Interactive reviewer workspace:** filter candidates by verdict (`Strong Fit`, `Moderate Fit`, `Weak Fit`), search by candidate name or skill, sort by score or name, and toggle **Practice Mode** (hide/show reference answers).
- **Ready for cloud & CI/CD:** includes a multi-stage `Dockerfile`, `render.yaml` Blueprint for free Render hosting, and a GitHub Actions workflow (`.github/workflows/ci-cd.yml`).

---

## Artifact Overview

<details>
<summary>Show project details (name, type, version, status, audience, stack…)</summary>

| Field | Value |
|---|---|
| **Project name** | TalentSense |
| **Project type** | Full-stack AI web application: Spring Boot 3 REST API + static HTML5/CSS3/JS UI |
| **Identifier** | `com.recruitment:recruitment-agent` |
| **Version** | `1.0.0` |
| **Status** | Active (Local & Render Docker CI/CD ready) |
| **Intended audience** | Technical recruiters, hiring managers, and interview panels screening candidate batches |
| **Industry** | HR Tech / Talent Acquisition / Recruitment AI |
| **Primary capability** | Generative AI Resume-to-JD Analysis & Candidate Fit Scoring |
| **Sub-capability** | Interview Q&A Generation (5 Technical + 3 Behavioral) & Formatted `.xlsx` Export |
| **Authentication & storage** | No login required • No database (stateless processing; reports saved to configured directory) |
| **Supported AI providers** | Any OpenAI-compatible chat completions API via LangChain4j `0.35.0` (Capgemini GEP, Google Gemini `/v1beta/openai` e.g. `gemini-3.5-flash-lite`, or OpenAI `gpt-4o`) |
| **Frontend / Backend** | HTML5 + External CSS3 + Vanilla JS / Java 17 + Spring Boot 3.3.5 + PDFBox 3.0.3 + Apache POI 5.3.0 |

</details>

---

## How It Works

![TalentSense Workspace Background](src/main/resources/static/images/bg-laptop.jpg)

1. **Upload the Job Description & Resumes:** drag and drop (or browse) 1 job description file and 1 or more candidate resumes in `.pdf`, `.docx`, or `.txt` format (up to `100MB` per file / `500MB` per request).
2. **Extract document text:** `DocumentTextExtractor` parses uploaded documents cleanly:
   - **PDF:** extracted via Apache PDFBox (`Loader.loadPDF` + `PDFTextStripper`).
   - **DOCX:** extracted via Apache POI (`XWPFDocument` paragraphs and table cells).
   - **TXT:** read as UTF-8 plain text.
3. **Evaluate each candidate via LLM:** `RecruitmentService.analyze()` sends the extracted JD and resume to the configured `OpenAiChatModel` with a strict JSON schema prompt.
4. **Parse & normalize results:** `cleanupJson()` strips any markdown code fences and Jackson `ObjectMapper` deserializes the payload into `CandidateAnalysis` (falling back to the uploaded filename if `candidateName` is blank or `"Unknown"`).
5. **Generate structured Excel workbook:** `RecruitmentService.writeExcel()` creates `candidate_analysis_<timestamp>.xlsx` in `recruitment.report-directory` with 12 auto-filtered, styled columns and frozen header row.
6. **Explore the interactive dashboard:** `index.html` displays the summary stats banner, clickable comparison table, SVG score rings, matching/missing skill chips, search/filter/sort toolbar, and collapsible **Technical** & **Behavioral** Q&A tabs.

---

## Why This Project Exists

Recruiters and engineering managers routinely spend hours reading inconsistent resume formats, cross-checking required skills against job descriptions, drafting role-specific interview questions, and manually compiling feedback into spreadsheets. The result is:

- slow turnaround between resume intake and interview scheduling,
- inconsistent evaluation criteria across reviewers,
- generic interview questions disconnected from a candidate's actual experience,
- manual spreadsheet formatting overhead for every hiring batch,
- unnecessary complexity when teams just want a fast, stateless screening tool.

**TalentSense** is built for **structured, transparent, stateless candidate evaluation**:

1. **Zero database, zero login:** resumes and JDs are processed in memory for the active request without storing candidate PII in a database.
2. **Environment-driven AI credentials:** `GEP_API_KEY`, `GEP_BASE_URL`, and `GEP_MODEL_NAME` are injected via environment variables—never hardcoded or exposed to the frontend browser.
3. **Human-in-the-loop design:** prompts explicitly enforce `0–100` scoring, forbid inferring protected traits, and keep final hiring decisions with the recruiter.
4. **Universal OpenAI-compatible client:** works seamlessly with Capgemini GEP, Google Gemini's OpenAI-compatible endpoint (`gemini-3.5-flash-lite`), or OpenAI (`gpt-4o`) through env vars alone.
5. **Polished glassmorphic UI:** pure external CSS (`styles.css`, zero CSS frameworks) with a blurred laptop workspace backdrop, cursor-reactive spotlight, and smooth micro-interactions.

---

## Features

- **Glassmorphic workspace with blurred laptop backdrop:**
  - full-screen workspace photo ([bg-laptop.jpg](src/main/resources/static/images/bg-laptop.jpg)) with CSS blur, ambient gradients, subtle pointer parallax, and zero framework dependencies in [styles.css](src/main/resources/static/css/styles.css);
  - 3-step visual workflow stepper (`1. Upload JD & Resumes` → `2. AI Screening & Scoring` → `3. Review Insights & Q&A`).
- **Interactive multi-format document dropzones:**
  - supports `.pdf`, `.docx`, and `.txt` for both Job Description and multiple Resumes;
  - incremental resume adding, duplicate prevention, file extension badges, file sizes, individual `×` removal, and live readiness summary.
- **Interactive results dashboard & filtering:**
  - verdict filter pills (`All`, `Strong Fit`, `Moderate Fit`, `Weak Fit`) with live counts;
  - real-time search across candidate names, skills, and strengths, plus sorting (`Score: High → Low`, `Score: Low → High`, `Name: A → Z`);
  - clickable summary table rows that scroll directly to and open the candidate's detail card.
- **Visual candidate cards & interview Q&A studio:**
  - animated SVG score donut rings, color-coded matching (`✓`) and missing (`!`) skill chips, key strengths, weaknesses, and next-step recommendation;
  - tabbed **All / Technical / Behavioral** question views, **Practice Mode** (*Hide/Show Reference Answers*), and one-click **Copy All Q&A** & **Copy Path** buttons with toast notifications.
- **Production observability & cloud deployment:**
  - Spring Boot Actuator endpoints (`/actuator/health`, `info`, `metrics`, `prometheus`) and [apm.yml](src/main/resources/apm.yml) configuration;
  - multi-stage [Dockerfile](Dockerfile), [render.yaml](render.yaml) Blueprint, and GitHub Actions [ci-cd.yml](.github/workflows/ci-cd.yml).

---

## Prerequisites

| Requirement | Version / notes |
|---|---|
| Java (JDK) | Java 17+ (built & tested with Eclipse Adoptium JDK `17.0.9`) |
| Apache Maven | `3.9+` (tested with Maven `3.9.9`) |
| AI API Key | `GEP_API_KEY` set via environment variable (supports Capgemini GEP, Google Gemini OpenAI-compatible endpoint, or OpenAI) |

---

## Installation and Local Setup

Open the project root (`recruitment-agent-final`) and configure your AI provider environment variables before launching Spring Boot.

1. **Set environment variables (PowerShell — Google Gemini OpenAI-compatible example):**

```powershell
cd "C:\lavishproject\Download the complete Recruitment Agent project\recruitment-agent-final"
$env:GEP_API_KEY = "<your-api-key>"
$env:GEP_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/openai"
$env:GEP_MODEL_NAME = "gemini-3.5-flash-lite"
```

2. **Optional — Capgemini GEP or OpenAI configuration:**

```powershell
# Capgemini GEP (uses defaults from application.properties)
$env:GEP_API_KEY = "<your-gep-api-key>"

# Standard OpenAI
$env:GEP_API_KEY = "<your-openai-api-key>"
$env:GEP_BASE_URL = "https://api.openai.com/v1"
$env:GEP_MODEL_NAME = "gpt-4o"
```

3. **Build and run the Spring Boot application:**

```powershell
mvn clean package -DskipTests
mvn spring-boot:run
```

4. **Open in browser:**
   - Web UI: `http://localhost:8080/`
   - Health Check: `http://localhost:8080/actuator/health`
   - Test Endpoint: `http://localhost:8080/ai/test`

### API Endpoints and Architecture

<details>
<summary>Show backend endpoints, Actuator routes, and Spring configuration</summary>

| Component | Endpoint / Path | Purpose |
|---|---|---|
| Web UI | `GET /` | Serves static dashboard (`src/main/resources/static/index.html`, `css/styles.css`, `images/bg-laptop.jpg`) |
| Sanity Check | `GET /ai/test` | Returns `"Recruitment Agent Running Successfully!"` (`RecruitmentController`) |
| Batch Analysis | `POST /ai/upload` | Accepts `multipart/form-data` (`jdFile` + `files[]`), runs LLM analysis, writes `.xlsx`, returns `AnalysisBatchResponse` |
| Health & Metrics | `GET /actuator/health`, `/actuator/info`, `/actuator/metrics`, `/actuator/prometheus` | Exposes Spring Boot Actuator observability endpoints |
| Error Handling | `ApiExceptionHandler` | `@RestControllerAdvice` returning HTTP `400` JSON `{ "error": "..." }` on unhandled exceptions |

</details>

---

## Usage

Open `http://localhost:8080/` (or your deployed Render URL)—no sign-up or login screen is shown.

| Action | How to trigger in the UI | Outcome |
|---|---|---|
| Upload Job Description | Drag & drop or click **Choose File** in the JD card | Loads a single `.pdf`, `.docx`, or `.txt` job description |
| Upload Candidate Resumes | Drag & drop or click **Add Resumes** | Queues one or multiple resumes with duplicate prevention and `×` remove buttons |
| Run AI screening | Click **Analyze Candidates** | Posts `jdFile` and `files` to `POST /ai/upload` and displays progress bar |
| Filter & sort candidates | Use verdict pills, search box, or sort dropdown | Filters results live by verdict, name, or skill and sorts by score or name |
| Review & practice Q&A | Click **Open Interview Q&A** on any candidate card | Switches between `All`, `Technical`, and `Behavioral`, toggles **Practice Mode**, or copies Q&A |

> [!NOTE]
> Use **Hide Answers (Practice Mode)** inside any candidate's Q&A panel during live interviews so interviewers can read the tailored questions first and reveal reference answers only when needed.

### Inputs, Parameters and Outputs

<details>
<summary>Show inputs, environment parameters, and JSON output schema</summary>

| | Item | Details |
|---|---|---|
| **Inputs** | `jdFile` (`MultipartFile`) | Single job description document (`.pdf`, `.docx`, or `.txt`) |
| | `files` (`MultipartFile[]`) | One or more candidate resume documents (`.pdf`, `.docx`, or `.txt`) |
| **Parameters** | `GEP_API_KEY` | Required API key injected into `gep.api.key` |
| | `GEP_BASE_URL` | OpenAI-compatible base URL (default: `https://openai.generative.engine.capgemini.com/v1`) |
| | `GEP_MODEL_NAME` | Target chat model (default: `openai.gpt-4o`; `gemini-3.5-flash-lite` in `render.yaml`) |
| | `REPORT_DIRECTORY` | Output folder for `.xlsx` files (default: `${user.home}/Downloads`; `/tmp/reports` on Render) |
| | `PORT` | Server listen port via `server.port=${PORT:8080}` |
| **Outputs** | `POST /ai/upload` JSON | Returns `AnalysisBatchResponse`: `message`, `excelFile`, and `candidates[]` (`candidateName`, `matchScore`, `matchingSkills`, `missingSkills`, `strengths`, `weaknesses`, `recommendation`, `finalVerdict`, `interviewQuestions[]`) |

</details>

### Example Output

Below is an abbreviated sample of the JSON payload returned by `POST /ai/upload` and rendered in [index.html](src/main/resources/static/index.html).

<details>
<summary>Show example analysis response (abbreviated)</summary>

```json
{
  "message": "Analysis completed",
  "excelFile": "C:\\Users\\lokes\\Downloads\\candidate_analysis_1796540620036.xlsx",
  "candidates": [
    {
      "candidateName": "Lavish Kumar",
      "matchScore": 75,
      "matchingSkills": "Java 17, Spring Boot, REST APIs, Git",
      "missingSkills": "Spring Boot 3, PostgreSQL, Docker, Senior-level experience",
      "strengths": "Strong core foundation in Java 17 and Spring Boot with relevant backend development experience.",
      "weaknesses": "Lacks specific experience with Spring Boot 3, PostgreSQL, Docker, and does not meet the senior-level tenure requirement.",
      "recommendation": "Interview to assess foundational backend skills and ability to upskill on missing tech stack components.",
      "finalVerdict": "Moderate Fit",
      "interviewQuestions": [
        {
          "type": "Technical",
          "question": "Can you explain the key features introduced in Java 17 that you have used in your backend development?",
          "referenceAnswer": "The candidate should mention features like sealed classes, pattern matching for switch, and performance improvements, relating them to clean code practices used in their 3 years of experience."
        },
        {
          "type": "Behavioral",
          "question": "Describe a situation where you had to quickly learn a new technology or tool to deliver a project on time.",
          "referenceAnswer": "The candidate should share a specific example demonstrating adaptability, self-learning capability, and successful project delivery despite an initial knowledge gap."
        }
      ]
    }
  ]
}
```

</details>

### Exporting and Reviewing Excel Reports

1. Every completed `/ai/upload` batch automatically writes a timestamped Excel file (`candidate_analysis_<timestamp>.xlsx`) in `recruitment.report-directory` (defaulting to your `Downloads` folder locally or `/tmp/reports` in Render).
2. Click **Copy Path** in the results summary banner to copy the generated `.xlsx` file path to your clipboard.
3. Open the workbook in Microsoft Excel or LibreOffice Calc—headers are styled in dark blue with white bold text, wrapped cells, frozen top row, and auto-filters enabled.

| Column Group | Included Columns | Formatting |
|---|---|---|
| Candidate & Scoring | `Candidate Name`, `Match Score`, `Final Verdict` | Integer score + verdict text, frozen header row |
| Skill & Fit Breakdown | `Matching Skills`, `Missing Skills`, `Strengths`, `Weaknesses`, `Recommendation` | Text wrapping, top-aligned cells, auto-filter enabled |
| Interview Q&A | `Technical Questions`, `Technical Reference Answers`, `Behavioral Questions`, `Behavioral Reference Answers` | Multi-line grouped questions & answers per candidate |

---

## Results and Demo Evidence

| Evidence | Location / Verification |
|---|---|
| Maven package build | `mvn -B package` built `target/recruitment-agent-1.0.0.jar` (`BUILD SUCCESS`) |
| Live health check (`GET /actuator/health`) | Verified HTTP `200` returning `{"status":"UP"}` |
| Sanity endpoint (`GET /ai/test`) | Verified HTTP `200` returning `"Recruitment Agent Running Successfully!"` |
| Static UI & asset delivery | Verified HTTP `200` for `/`, `/css/styles.css`, and `/images/bg-laptop.jpg` |
| Live AI analysis (`POST /ai/upload`) | Verified HTTP `200` end-to-end with `gemini-3.5-flash-lite`, returning `matchScore: 75`, 5 Technical + 3 Behavioral questions, and generated `.xlsx` output |
| Cloud deployment & CI/CD | Deployed on Render (`render.yaml` Docker service) with automated Maven CI workflow in [.github/workflows/ci-cd.yml](.github/workflows/ci-cd.yml) |

---

## Compatibility

| Capability | Local (`mvn spring-boot:run`) | Docker / Render Cloud | Supported File Formats |
|---|---|---|---|
| Web UI (`index.html` + `styles.css`) | ✓ | ✓ | Modern Desktop & Mobile Browsers |
| Document Extraction (`DocumentTextExtractor`) | ✓ | ✓ | `.pdf`, `.docx`, `.txt` |
| AI Scoring & Q&A (`RecruitmentService`) | ✓ | ✓ | Any OpenAI-compatible LLM endpoint |
| Excel Workbook Export (`Apache POI`) | ✓ (Downloads) | ✓ (`/tmp/reports` ephemeral) | `.xlsx` (OOXML) |

---

## Safety, Privacy and Limitations

| Area | Details |
|---|---|
| No login & zero database | The application stores no user accounts, cookies, or candidate profiles in a database; uploaded files are processed transiently per request. |
| API key isolation | `GEP_API_KEY` is read strictly server-side from environment variables and never exposed in frontend HTML/JS or committed to Git. |
| Responsible AI guardrails | System prompts explicitly instruct the model not to infer protected traits and affirm that final hiring decisions remain with the recruiter. |
| Limitations | • On Render's free tier, container disks are ephemeral (generated `.xlsx` files in `/tmp/reports` do not persist across container restarts) and idle services experience a cold-start delay.<br>• The LLM must return valid JSON matching `CandidateAnalysis`; malformed upstream model responses trigger an HTTP `400` error via `ApiExceptionHandler`.<br>• Automated headless Chrome DevTools inspection was unavailable in the build environment; verification was performed via `mvn -B package` and HTTP endpoint checks. |

---

## Repository Structure

<details>
<summary>Show repository tree</summary>

```text
recruitment-agent-final/
├── .apm/
│   ├── agents/
│   │   └── recruitment-analyst.agent.md             # TalentSense Recruitment Analyst specialist agent
│   ├── hooks/
│   │   ├── candidate-analysis-quality-gate.json     # PostToolUse secret-guard hook definition
│   │   └── scripts/
│   │       └── secret_guard_hook.py                 # Scans project files for hardcoded API keys/secrets
│   ├── prompts/
│   │   ├── generate-interview-qa.prompt.md          # Reusable 5 Technical + 3 Behavioral Q&A prompt
│   │   └── screen-candidates.prompt.md              # Reusable JD-to-resume JSON screening prompt
│   └── skills/
│       └── talentsense/
│           ├── SKILL.md                             # Skill contract and workflow
│           ├── assets/
│           │   └── evaluation-rubric-template.yaml  # Scoring scale, verdict thresholds & guardrails
│           ├── references/
│           │   └── analysis-schema.md               # CandidateAnalysis & AnalysisBatchResponse schema
│           └── scripts/
│               └── validate_analysis.py             # Validates analysis JSON schema & Q&A counts
├── .github/
│   └── workflows/
│       └── ci-cd.yml                                 # GitHub Actions CI/CD (JDK 17 Maven build + Render deploy hook)
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── recruitment/
│       │           └── agent/
│       │               ├── AnalysisBatchResponse.java  # Batch response record (message, excelFile, candidates)
│       │               ├── ApiExceptionHandler.java    # Global @RestControllerAdvice returning JSON errors
│       │               ├── Candidate.java              # Candidate name & resume model
│       │               ├── CandidateAnalysis.java      # Scored candidate evaluation & Q&A DTO
│       │               ├── DocumentTextExtractor.java  # PDF (PDFBox), DOCX (POI), and TXT text extractor
│       │               ├── InterviewQuestion.java      # Technical/Behavioral question & reference answer DTO
│       │               ├── MatchRequest.java           # Single JD/resume request payload
│       │               ├── RankingRequest.java         # Multi-candidate ranking request payload
│       │               ├── RecruitmentAgentApplication.java # Spring Boot entry point
│       │               ├── RecruitmentController.java  # REST controller (/ai/test, /ai/upload)
│       │               └── RecruitmentService.java     # LLM prompt orchestration & Apache POI Excel writer
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   │   └── styles.css                  # Pure external CSS (glassmorphism, blur backdrop, responsive grid)
│           │   ├── images/
│           │   │   └── bg-laptop.jpg               # Dark workspace laptop background image
│           │   └── index.html                      # Interactive dashboard, dropzones, filter/sort & Q&A UI
│           ├── apm.yml                             # APM metrics & tracing settings
│           └── application.properties              # Server port, GEP/OpenAI settings, multipart limits, Actuator config
├── .dockerignore                                     # Excludes target/, .git/, *.xlsx, .env from Docker context
├── .gitignore                                        # Excludes target/, *.xlsx, .env, OS metadata
├── Dockerfile                                        # Multi-stage Maven 3.9.9 + Temurin 17 JRE build (-Xmx350m)
├── pom.xml                                           # Spring Boot 3.3.5, LangChain4j 0.35.0, PDFBox 3.0.3, POI 5.3.0
├── README.md
└── render.yaml                                       # Render free Docker web service Blueprint specification
```

</details>

---

## Project Metadata

<details>
<summary>Show project metadata (name, stack, version, tags, capabilities)</summary>

| Field | Value |
|---|---|
| Workspace Path | `C:\lavishproject\Download the complete Recruitment Agent project\recruitment-agent-final` |
| Artifact ID | `recruitment-agent` (`com.recruitment`) |
| Brand Name | **TalentSense** |
| Version | `1.0.0` |
| Frontend Stack | HTML5, External CSS3 (Glassmorphism, Zero Frameworks), Vanilla JavaScript |
| Backend Stack | Java 17, Spring Boot 3.3.5, Spring Web, Spring Boot Actuator, LangChain4j 0.35.0 |
| Document & Export Libraries | Apache PDFBox `3.0.3`, Apache POI `5.3.0` (`poi-ooxml`), Jackson Databind |
| AI Integration | OpenAI-compatible `OpenAiChatModel` (`gemini-3.5-flash-lite` / `gpt-4o`) |
| Tags | `talentsense`, `recruitment-ai`, `spring-boot`, `java-17`, `langchain4j`, `resume-analyzer`, `excel-export`, `docker`, `render` |

</details>

---

## Development, Contributing and Feedback

```powershell
# Compile and package production JAR
mvn -B clean package

# Run locally on port 8080
mvn spring-boot:run

# Build and run with Docker locally
docker build -t talentsense .
docker run -p 8080:8080 -e GEP_API_KEY="your-key" -e GEP_BASE_URL="https://generativelanguage.googleapis.com/v1beta/openai" -e GEP_MODEL_NAME="gemini-3.5-flash-lite" talentsense
```

- Keep API keys strictly in environment variables (`GEP_API_KEY`) or cloud secrets (Render / GitHub Actions)—never commit keys to `application.properties` or version control.
- Customize evaluation criteria, question counts, or Excel column formatting directly in [RecruitmentService.java](src/main/java/com/recruitment/agent/RecruitmentService.java).
- Customize theme colors, background blur intensity, glassmorphism, and responsive breakpoints in [styles.css](src/main/resources/static/css/styles.css).
