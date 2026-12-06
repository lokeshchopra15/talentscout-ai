# TalentScout AI - Final Package

## Included enhancements
1. Generates 5 technical and 3 behavioral questions with reference answers, grounded in the uploaded resume and JD.
2. Creates structured Excel columns for score, matched skills, gaps, strengths, weaknesses, recommendation, verdict, questions, and answers.
3. Includes `apm.yml`, Spring Boot Actuator endpoints, and environment-driven APM settings.
4. Accepts JD and resumes as PDF, DOCX, or TXT documents.

## Run
1. Install Java 17 and Maven 3.9+.
2. Set the key without committing it:
   - Windows CMD: `set GEP_API_KEY=your-key`
   - PowerShell: `$env:GEP_API_KEY="your-key"`
   - Linux/macOS: `export GEP_API_KEY=your-key`
3. Run: `mvn spring-boot:run`
4. Open: `http://localhost:8080`
5. Health: `http://localhost:8080/actuator/health`

Generated Excel reports are saved to Downloads by default. Override with `REPORT_DIRECTORY`.
