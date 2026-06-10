package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class RegexRequest {
    @NotBlank(message = "正则表达式不能为空")
    private String pattern;

    private String flags;

    @NotBlank(message = "测试文本不能为空")
    private String text;
}
