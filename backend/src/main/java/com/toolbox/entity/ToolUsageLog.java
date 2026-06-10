package com.toolbox.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tool_usage_log")
public class ToolUsageLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long toolId;
    private Long userId;
    private String toolCode;
    private String inputSummary;
    private Integer resultStatus;
    private String ipAddress;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
