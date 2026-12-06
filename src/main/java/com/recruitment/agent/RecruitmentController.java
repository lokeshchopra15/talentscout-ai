package com.recruitment.agent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping("/ai")
public class RecruitmentController {
    private final RecruitmentService service;
    public RecruitmentController(RecruitmentService service){this.service=service;}
    @GetMapping("/test") public String test(){return "Recruitment Agent Running Successfully!";}
    @PostMapping(value="/upload", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public AnalysisBatchResponse upload(@RequestPart("jdFile") MultipartFile jdFile,
                                        @RequestPart("files") MultipartFile[] files) throws Exception {
        return service.analyzeDocuments(jdFile, files);
    }
    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(service.chat(request));
    }
}
