package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.service.FileToolService;
import com.toolbox.service.ToolUsageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tools/file")
public class FileToolController {

    @Autowired
    private FileToolService fileToolService;

    @Autowired
    private ToolUsageLogService logService;

    @PostMapping("/word-to-pdf")
    public Result<Map<String, String>> wordToPdf(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        String fileId = fileToolService.wordToPdf(file);
        logService.logUsage("WORD_TO_PDF", file.getOriginalFilename(), 1, getIp(request));
        Map<String, String> data = new HashMap<>();
        data.put("fileId", fileId);
        data.put("downloadUrl", "/api/tools/file/download/" + fileId);
        return Result.success(data);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable String fileId) {
        File file = fileToolService.getFile(fileId);
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"converted.pdf\"")
                .body(resource);
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
