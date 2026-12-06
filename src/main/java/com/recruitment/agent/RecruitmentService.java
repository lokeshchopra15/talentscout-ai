package com.recruitment.agent;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
public class RecruitmentService {
    private final OpenAiChatModel model;
    private final ObjectMapper objectMapper;
    private final DocumentTextExtractor extractor;
    private final Path reportDirectory;
    public RecruitmentService(@Value("${gep.api.key}") String apiKey,
                              @Value("${gep.base-url:https://openai.generative.engine.capgemini.com/v1}") String baseUrl,
                              @Value("${gep.model-name:openai.gpt-4o}") String modelName,
                              @Value("${recruitment.report-directory:${user.home}/Downloads}") String reportDirectory,
                              ObjectMapper objectMapper, DocumentTextExtractor extractor) throws Exception {
        this.model = OpenAiChatModel.builder().apiKey(apiKey).baseUrl(baseUrl).modelName(modelName).build();
        this.objectMapper = objectMapper;
        this.extractor = extractor;
        this.reportDirectory = Path.of(reportDirectory);
        Files.createDirectories(this.reportDirectory);
    }
    public CandidateAnalysis analyze(String jd, String resume, String fallbackName) throws Exception {
        String prompt = """
You are a senior recruitment analyst. Compare the resume with the job description and create interview preparation content.
Return ONLY valid JSON, with no markdown fences, using exactly this schema:
{"candidateName":"string","matchScore":0,"matchingSkills":"comma-separated","missingSkills":"comma-separated","strengths":"concise","weaknesses":"concise","recommendation":"concise next action","finalVerdict":"Strong Fit|Moderate Fit|Weak Fit","interviewQuestions":[{"type":"Technical|Behavioral","question":"string","referenceAnswer":"string"}]}
Rules: score must be 0-100; create 5 technical and 3 behavioral questions; questions and answers must be grounded in both JD and resume; do not infer protected traits; final decision remains with recruiter.
JOB DESCRIPTION:\n%s\nRESUME:\n%s
""".formatted(jd, resume);
        String json = cleanupJson(model.generate(prompt));
        CandidateAnalysis result = objectMapper.readValue(json, CandidateAnalysis.class);
        if (result.getCandidateName() == null || result.getCandidateName().isBlank() || "Unknown".equalsIgnoreCase(result.getCandidateName())) result.setCandidateName(fallbackName);
        return result;
    }
    public AnalysisBatchResponse analyzeDocuments(MultipartFile jdFile, MultipartFile[] resumeFiles) throws Exception {
        String jd = extractor.extract(jdFile);
        List<CandidateAnalysis> results = new ArrayList<>();
        for (MultipartFile file : resumeFiles) results.add(analyze(jd, extractor.extract(file), file.getOriginalFilename()));
        String fileName = "candidate_analysis_" + System.currentTimeMillis() + ".xlsx";
        Path output = reportDirectory.resolve(fileName);
        writeExcel(results, output);
        return new AnalysisBatchResponse("Analysis completed", output.toString(), results);
    }
    public String chat(ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Please enter a message.");
        }
        String currentDateTime = (request.clientTime() != null && !request.clientTime().isBlank())
                ? request.clientTime().trim()
                : ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);
        StringBuilder prompt = new StringBuilder();
        prompt.append("""
You are TalentSense AI Assistant, a friendly, articulate, and helpful recruitment assistant.
- Current Date & Time: %s. Always use this exact date and time if the user asks for today's date, day, or time.
- If the recruiter greets you or makes casual conversation (e.g., "hello", "what's up", "how are you doing"), respond warmly and naturally first, then briefly mention how you can help (evaluating candidates, generating extra technical/behavioral questions, comparing resumes, or drafting outreach messages).
- If analyzed candidate data is provided below, use those exact details when answering questions, comparing candidates, or generating additional interview questions and reference answers.
- Keep responses clear, well-structured, and concise. Do not infer protected traits; final hiring decisions remain with the recruiter.
""".formatted(currentDateTime));
        if (request.candidates() != null && !request.candidates().isEmpty()) {
            prompt.append("\nANALYZED CANDIDATES CONTEXT:\n");
            for (CandidateAnalysis c : request.candidates()) {
                prompt.append("- Name: ").append(c.getCandidateName())
                      .append(" | Score: ").append(c.getMatchScore())
                      .append(" | Verdict: ").append(c.getFinalVerdict())
                      .append(" | Matching Skills: ").append(c.getMatchingSkills())
                      .append(" | Missing Skills: ").append(c.getMissingSkills())
                      .append(" | Strengths: ").append(c.getStrengths())
                      .append(" | Weaknesses: ").append(c.getWeaknesses())
                      .append(" | Recommendation: ").append(c.getRecommendation())
                      .append("\n");
            }
        }
        if (request.history() != null && !request.history().isEmpty()) {
            prompt.append("\nRECENT CONVERSATION:\n");
            int start = Math.max(0, request.history().size() - 10);
            for (int i = start; i < request.history().size(); i++) {
                ChatRequest.ChatTurn turn = request.history().get(i);
                if (turn != null && turn.content() != null && !turn.content().isBlank()) {
                    String speaker = "assistant".equalsIgnoreCase(turn.role()) ? "Assistant" : "Recruiter";
                    prompt.append(speaker).append(": ").append(turn.content().trim()).append("\n");
                }
            }
        }
        prompt.append("\nRecruiter: ").append(request.message().trim()).append("\nAssistant:");
        return model.generate(prompt.toString()).trim();
    }
    private void writeExcel(List<CandidateAnalysis> list, Path output) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(output.toFile())) {
            Sheet sheet = wb.createSheet("Candidate Summary");
            String[] headers = {"Candidate Name","Match Score","Matching Skills","Missing Skills","Strengths","Weaknesses","Recommendation","Final Verdict","Technical Questions","Technical Reference Answers","Behavioral Questions","Behavioral Reference Answers"};
            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex()); headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font hf = wb.createFont(); hf.setBold(true); hf.setColor(IndexedColors.WHITE.getIndex()); headerStyle.setFont(hf);
            CellStyle wrap = wb.createCellStyle(); wrap.setWrapText(true); wrap.setVerticalAlignment(VerticalAlignment.TOP);
            Row h = sheet.createRow(0);
            for(int i=0;i<headers.length;i++){ Cell c=h.createCell(i); c.setCellValue(headers[i]); c.setCellStyle(headerStyle); }
            int r=1;
            for(CandidateAnalysis a:list){
                StringBuilder tq=new StringBuilder(), ta=new StringBuilder(), bq=new StringBuilder(), ba=new StringBuilder();
                for(InterviewQuestion q:a.getInterviewQuestions()){
                    boolean behavioral="Behavioral".equalsIgnoreCase(q.getType());
                    (behavioral?bq:tq).append((behavioral?bq:tq).length()==0?"":"\n").append(q.getQuestion());
                    (behavioral?ba:ta).append((behavioral?ba:ta).length()==0?"":"\n").append(q.getReferenceAnswer());
                }
                Row row=sheet.createRow(r++); Object[] v={a.getCandidateName(),a.getMatchScore(),a.getMatchingSkills(),a.getMissingSkills(),a.getStrengths(),a.getWeaknesses(),a.getRecommendation(),a.getFinalVerdict(),tq.toString(),ta.toString(),bq.toString(),ba.toString()};
                for(int i=0;i<v.length;i++){Cell c=row.createCell(i); if(v[i] instanceof Integer n)c.setCellValue(n);else c.setCellValue(String.valueOf(v[i]));c.setCellStyle(wrap);}
            }
            sheet.createFreezePane(0,1); sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0,Math.max(0,r-1),0,headers.length-1));
            for(int i=0;i<headers.length;i++) sheet.setColumnWidth(i, i<2?5000:9000);
            wb.write(out);
        }
    }
    private String cleanupJson(String value){ String s=value.trim(); if(s.startsWith("```")){s=s.replaceFirst("^```(?:json)?\\s*","");s=s.replaceFirst("\\s*```$","");} return s; }
}
