package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.dto.CryptoRequest;
import com.toolbox.service.CryptoToolService;
import com.toolbox.service.ToolUsageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tools/crypto")
public class CryptoToolController {

    @Autowired
    private CryptoToolService cryptoToolService;

    @Autowired
    private ToolUsageLogService logService;

    @PostMapping("/aes")
    public Result<Map<String, String>> aes(@Valid @RequestBody CryptoRequest request, HttpServletRequest httpRequest) {
        String result = cryptoToolService.aesProcess(request.getText(), request.getKey(), request.getAction());
        logService.logUsage("AES", request.getAction(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/des")
    public Result<Map<String, String>> des(@Valid @RequestBody CryptoRequest request, HttpServletRequest httpRequest) {
        String result = cryptoToolService.desProcess(request.getText(), request.getKey(), request.getAction());
        logService.logUsage("DES", request.getAction(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/md5")
    public Result<Map<String, String>> md5(@RequestBody Map<String, String> body, HttpServletRequest httpRequest) {
        String text = body.get("text");
        if (text == null || text.isEmpty()) {
            return Result.error(400, "Text content is required");
        }
        String result = cryptoToolService.md5(text);
        logService.logUsage("MD5", "DIGEST", 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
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
