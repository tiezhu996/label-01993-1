package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class RegexTestRequest {
    @NotBlank(message = "Regex pattern is required")
    private String pattern;

    @NotBlank(message = "Test text is required")
    private String text;

    private String flags;
}
