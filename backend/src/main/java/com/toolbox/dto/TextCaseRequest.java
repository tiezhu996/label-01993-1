package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class TextCaseRequest {
    @NotBlank(message = "Text content is required")
    private String text;

    @NotBlank(message = "Convert type is required")
    private String type; // UPPER, LOWER, CAPITALIZE, CAMEL, SNAKE, KEBAB, SWAP
}
