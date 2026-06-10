package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RegexRequest {
    @NotBlank(message = "Pattern is required")
    private String pattern;

    @NotNull(message = "Text is required")
    private String text;

    /** Optional flags string like "gim" - g(global), i(case-insensitive), m(multiline), s(dotall) */
    private String flags;
}
