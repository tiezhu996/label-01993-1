package com.toolbox.controller;

import com.toolbox.common.Result;
import com.toolbox.dto.Base64Request;
import com.toolbox.dto.HashRequest;
import com.toolbox.dto.RegexRequest;
import com.toolbox.dto.TextCaseRequest;
import com.toolbox.dto.UrlEncodeRequest;
import com.toolbox.service.TextToolService;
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
@RequestMapping("/api/tools/text")
public class TextToolController {

    @Autowired
    private TextToolService textToolService;

    @Autowired
    private ToolUsageLogService logService;

    @PostMapping("/case-convert")
    public Result<Map<String, String>> caseConvert(@Valid @RequestBody TextCaseRequest request, HttpServletRequest httpRequest) {
        String result = textToolService.convertCase(request.getText(), request.getType());
        logService.logUsage("CASE_CONVERT", request.getType(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/base64")
    public Result<Map<String, String>> base64(@Valid @RequestBody Base64Request request, HttpServletRequest httpRequest) {
        String result = textToolService.base64Process(request.getText(), request.getAction());
        logService.logUsage("BASE64", request.getAction(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/url-encode")
    public Result<Map<String, String>> urlEncode(@Valid @RequestBody UrlEncodeRequest request, HttpServletRequest httpRequest) {
        String result = textToolService.urlEncode(request.getText(), request.getAction());
        logService.logUsage("URL_ENCODE", request.getAction(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/hash")
    public Result<Map<String, String>> hash(@Valid @RequestBody HashRequest request, HttpServletRequest httpRequest) {
        String result = textToolService.hash(request.getText(), request.getAlgorithm());
        logService.logUsage("HASH", request.getAlgorithm(), 1, getIp(httpRequest));
        Map<String, String> data = new HashMap<>();
        data.put("result", result);
        return Result.success(data);
    }

    @PostMapping("/regex-test")
    public Result<Map<String, Object>> regexTest(@Valid @RequestBody RegexRequest request, HttpServletRequest httpRequest) {
        Map<String, Object> result = textToolService.regexTest(request.getPattern(), request.getText(), request.getFlags());
        String inputSummary = "pattern=" + request.getPattern() + ", flags=" + request.getFlags();
        logService.logUsage("REGEX_TEST", inputSummary, 1, getIp(httpRequest));
        return Result.success(result);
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
