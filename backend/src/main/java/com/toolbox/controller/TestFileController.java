package com.toolbox.controller;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;

/**
 * Provides a sample .docx file for testing the Word-to-PDF conversion feature.
 */
@RestController
@RequestMapping("/api/tools/file")
public class TestFileController {

    @GetMapping("/sample-docx")
    public ResponseEntity<byte[]> downloadSampleDocx() throws Exception {
        XWPFDocument document = new XWPFDocument();

        XWPFParagraph title = document.createParagraph();
        title.setStyle("Title");
        XWPFRun titleRun = title.createRun();
        titleRun.setText("Online Toolbox - Sample Document");
        titleRun.setBold(true);
        titleRun.setFontSize(20);

        XWPFParagraph blank = document.createParagraph();
        blank.createRun().setText("");

        String[] lines = {
            "This is a sample Word document generated for testing the Word-to-PDF conversion tool.",
            "",
            "Features of the Online Toolbox:",
            "1. Text case conversion (uppercase, lowercase, camelCase, etc.)",
            "2. Base64 encoding and decoding",
            "3. URL encoding and decoding",
            "4. Hash generation (MD5, SHA-1, SHA-256, SHA-512)",
            "5. Word to PDF conversion",
            "6. AES / DES encryption and decryption",
            "7. MD5 message digest",
            "",
            "Chinese text test / \u4e2d\u6587\u6d4b\u8bd5:",
            "\u8fd9\u662f\u4e00\u6bb5\u4e2d\u6587\u6d4b\u8bd5\u5185\u5bb9\uff0c\u7528\u4e8e\u9a8c\u8bc1 Word \u8f6c PDF \u529f\u80fd\u662f\u5426\u652f\u6301\u4e2d\u6587\u5b57\u7b26\u3002",
            "\u5728\u7ebf\u5de5\u5177\u7bb1\u63d0\u4f9b\u4e86\u591a\u79cd\u5b9e\u7528\u5de5\u5177\uff0c\u5305\u62ec\u6587\u672c\u5904\u7406\u3001\u6587\u4ef6\u8f6c\u6362\u548c\u52a0\u89e3\u5bc6\u7b49\u529f\u80fd\u3002",
            "",
            "Thank you for using Online Toolbox!"
        };

        for (String line : lines) {
            XWPFParagraph para = document.createParagraph();
            XWPFRun run = para.createRun();
            run.setText(line);
            run.setFontSize(12);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        document.write(out);
        document.close();

        byte[] content = out.toByteArray();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sample-test.docx\"")
                .contentLength(content.length)
                .body(content);
    }
}
