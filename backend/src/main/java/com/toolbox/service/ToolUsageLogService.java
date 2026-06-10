package com.toolbox.service;

import com.toolbox.entity.ToolUsageLog;
import com.toolbox.mapper.ToolUsageLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ToolUsageLogService {

    @Autowired
    private ToolUsageLogMapper logMapper;

    @Async
    public void logUsage(String toolCode, String inputSummary, int resultStatus, String ipAddress) {
        try {
            ToolUsageLog usageLog = new ToolUsageLog();
            usageLog.setToolCode(toolCode);
            usageLog.setInputSummary(inputSummary != null && inputSummary.length() > 200
                    ? inputSummary.substring(0, 200) : inputSummary);
            usageLog.setResultStatus(resultStatus);
            usageLog.setIpAddress(ipAddress);
            logMapper.insert(usageLog);
        } catch (Exception e) {
            log.error("Failed to log tool usage: {}", e.getMessage());
        }
    }
}
