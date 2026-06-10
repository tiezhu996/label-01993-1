package com.toolbox.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class HashRequest {
    @NotBlank(message = "Text content is required")
    private String text;

    @NotBlank(message = "Algorithm is required")
    private String algorithm; // MD5, SHA1, SHA256, SHA512
}
