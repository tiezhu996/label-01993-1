package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class RegexRequest {
    @NotBlank(message = "Pattern is required")
    private String pattern;

    @NotBlank(message = "Text content is required")
    private String text;

    private String flags;
}
