package com.recruitment.agent;
import java.io.IOException;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
@Component
public class DocumentTextExtractor {
    public String extract(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) {
            try (PDDocument doc = Loader.loadPDF(file.getBytes())) { return new PDFTextStripper().getText(doc); }
        }
        if (name.endsWith(".docx")) {
            try (XWPFDocument doc = new XWPFDocument(file.getInputStream())) {
                StringBuilder out = new StringBuilder();
                doc.getParagraphs().forEach(p -> out.append(p.getText()).append('\n'));
                doc.getTables().forEach(t -> t.getRows().forEach(r -> r.getTableCells().forEach(c -> out.append(c.getText()).append(' '))));
                return out.toString();
            }
        }
        if (name.endsWith(".txt")) return new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
        throw new IllegalArgumentException("Unsupported document. Upload PDF, DOCX, or TXT.");
    }
}
